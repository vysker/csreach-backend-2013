package com.csreach.servermanager.checker;

import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;

import com.csreach.formats.Constants;
import com.github.koraktor.steamcondenser.exceptions.SteamCondenserException;
import com.github.koraktor.steamcondenser.steam.servers.SourceServer;
import com.mongodb.BasicDBObject;
import com.mongodb.DB;
import com.mongodb.DBCollection;
import com.mongodb.DBObject;
import com.mongodb.Mongo;
import com.mongodb.MongoURI;

public class EndGameTimer implements Runnable{
	private Mongo mongoClient;
	private DB db;
	private DBCollection activeCol;
	private DBCollection availableCol;
	private DBCollection downCol;
	private DBObject dbo;
	
	private SourceServer server;
	
	public EndGameTimer(SourceServer server, DBObject dbo){
		this.server = server;
		this.dbo = dbo;

		try {
			// Connect with MongoDB that holds the requests
			mongoClient = Mongo.Holder.singleton().connect(new MongoURI("mongodb://" + Constants.ADDRESS));
			
			// We will be using the csreach database
			db = mongoClient.getDB("gameservers");
			
			activeCol = db.getCollection("active");
			availableCol = db.getCollection("available");
			downCol = db.getCollection("down");
		} catch (UnknownHostException uhe) {
			System.err.println("Failed to establish a connection with MongoDB");
		}
	}
	
	@Override
	public void run(){
		try {
			Thread.sleep(30000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		
		String rconpass = dbo.get("rconpass").toString();
		
		try {
			// Establish a connection to the server
			server.initialize();
			
			server.rconAuth(rconpass); // Authorize with RCON
			server.rconExec("kickall Match is over"); // Disconnect everyone from the game
			
			// Generate a new password, so players can't reconnect to it once the match is over
			int newPassword = (int)System.currentTimeMillis(); // TODO: Base64 password generaten
			server.rconExec("sv_password " + newPassword); // Apply the new password to the server
			
			// Create a new DBObject with the updated info (new password)
			DBObject newServerInfo = new BasicDBObject("ip", dbo.get("ip")).append("port", dbo.get("port")).append("rconpass", dbo.get("rconpass")).append("serverpass", newPassword);
			
			// The server is no longer active, therefore it can be added to the available collection again
			activeCol.remove(dbo);
			availableCol.insert(newServerInfo);
		} catch (SteamCondenserException e) {
			e.printStackTrace();
		} catch (TimeoutException e) {
			// In case this server went down, add it to the down collection
			activeCol.remove(dbo);
			downCol.insert(dbo);
		}
	}

}
