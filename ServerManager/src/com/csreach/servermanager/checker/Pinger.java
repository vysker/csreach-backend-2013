package com.csreach.servermanager.checker;

import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;

import com.csreach.formats.Constants;
import com.github.koraktor.steamcondenser.exceptions.SteamCondenserException;
import com.github.koraktor.steamcondenser.steam.servers.SourceServer;
import com.mongodb.DB;
import com.mongodb.DBCollection;
import com.mongodb.DBCursor;
import com.mongodb.DBObject;
import com.mongodb.Mongo;
import com.mongodb.MongoURI;

public class Pinger implements Runnable{
	private Mongo mongoClient;
	private DB db;
	private DBCollection activeCol;
	private DBCollection availableCol;
	private DBCollection downCol;
	private DBObject dbo;
	private DBCursor cursor;
	
	private SourceServer server;
	
	public Pinger(){
		try {
			// Connect with MongoDB that holds the requests
			mongoClient = Mongo.Holder.singleton().connect(new MongoURI("mongodb://" + Constants.ADDRESS));
			
			// We will be using the csreach database
			db = mongoClient.getDB("gameservers");
			
			// Create a reference to the collections we will be using
			activeCol = db.getCollection("active");
			availableCol = db.getCollection("available");
			downCol = db.getCollection("down");
		} catch (UnknownHostException uhe) {
			System.err.println("Failed to establish a connection with MongoDB");
		}
	}
	
	@Override
	public void run() {
		while(activeCol.count() > 0 || availableCol.count() > 0){
			detectDownedServers(availableCol);
			detectDownedServers(activeCol);
			
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}

			detectUpServers();
		}
	}
	
	// db.available.insert({ip:"46.129.127.81", port:"27015", rconpass:"1337", serverpass:"123"});
	
	private void detectDownedServers(DBCollection collection){
		String rconpass;
		String ip;
		int port;
		
		if(collection.count() > 0){
			cursor = collection.find();
			
			while(cursor.hasNext()){
				dbo = cursor.next();
				rconpass = dbo.get("rconpass").toString();
				ip = dbo.get("ip").toString();
				port = Integer.valueOf(dbo.get("port").toString());
				
				try {
					// Try to establish a connection to the server
					server = new SourceServer(ip, port);
					server.initialize();
					
					server.rconAuth(rconpass); // Authorize RCON
					String roundStatus = server.rconExec("mp_dump_timers"); // Get the current game status (is the game finished yet?)
					
					System.out.println(roundStatus); // Debugging
					
					if(roundStatus.contains("Game is over!")){ // If the game is over
						new Thread(new EndGameTimer(server, dbo)).start(); // Start a new EndGameTimer in a separate thread that will disconnect everyone after the post-match waiting time is over.
					}
				} catch (SteamCondenserException e) {
					e.printStackTrace();
				} catch (TimeoutException e) {
					// Connection to server could not be established, therefore,
					// remove it from the collection and add it to the
					// down collection.
					collection.remove(dbo);
					downCol.insert(dbo);
				}
			}
		}
	}
	
	private void detectUpServers(){
		String ip;
		int port;
		
		if(downCol.count() > 0){
			cursor = downCol.find();
			
			while(cursor.hasNext()){
				dbo = cursor.next();
				ip = dbo.get("ip").toString();
				port = Integer.valueOf(dbo.get("port").toString());
				
				try {
					// Try to establish a connection to the server
					server = new SourceServer(ip, port);
					server.initialize();
					
					// Getting past the previous section means that the server
					// is up again. Therefore it can be added to the available
					// collection again.
					downCol.remove(dbo);
					availableCol.insert(dbo);
				} catch (SteamCondenserException e) {
					e.printStackTrace();
				} catch (TimeoutException e) {
					System.err.println("Server still down...");
				}
			}
		}
	}

}
