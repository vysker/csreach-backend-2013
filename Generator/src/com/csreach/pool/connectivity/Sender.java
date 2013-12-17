package com.csreach.pool.connectivity;

import java.net.UnknownHostException;

import com.csreach.formats.Constants;
import com.csreach.formats.Request;
import com.csreach.pool.resources.RequestGenerator;
import com.csreach.ui.generator.GeneratorUI;
import com.mongodb.BasicDBObject;
import com.mongodb.BasicDBObjectBuilder;
import com.mongodb.DB;
import com.mongodb.DBCollection;
import com.mongodb.DBObject;
import com.mongodb.Mongo;
import com.mongodb.MongoURI;

/**
 * Has several methods to communicate with a Mongo database that holds the
 * requests. Provides methods for sending randomly generated requests to the
 * database. Used for debugging.
 */
public class Sender implements Runnable{
	private Mongo mongoClient;
	private DB db;
	private DBCollection pendingCol;
	private DBCollection allocatedCol;
	private DBCollection matchedCol;
	
	private long p, a, m; // 
	
	/**
	 * Default constructor that simply calls connect() and nothing else.
	 */
	public Sender(){
		connect();
	}
	
	/**
	 * Connects with the database that holds the requests. Sets up the
	 * references to the collections in the database.
	 */
	public void connect(){
		try {
			// Connect with a MongoDB that holds the requests
			mongoClient = Mongo.Holder.singleton().connect(new MongoURI("mongodb://" + Constants.ADDRESS));

			// We will be using the csreach database
			db = mongoClient.getDB("csreach");

			// Create a reference to the collections we will be using
			pendingCol = db.getCollection("pending");
			allocatedCol = db.getCollection("allocated");
			matchedCol = db.getCollection("matched");
		} catch (UnknownHostException uhe) {
			System.err.println("Failed to establish a connection with MongoDB");
		}
	}
	
	/**
	 * Inserts the desired amount of randomly generated requests into MongoDB.
	 * The requests will be inserted into the pending collection.
	 * <br><br>
	 * Will determine a random group size (1-5) and three randomly chosen maps.
	 * 
	 * @param amount of requests to be generated
	 */
	public void sendRequests(int amount){
		for(int i = 0; i < amount; i++){
			int groupSize = 1 + (int)(Math.random() * ((5 - 1) + 1));
			Request r = RequestGenerator.generateRandomRequest(groupSize, 3);
			BasicDBObject dbObject = new BasicDBObject("requestid", r.getRequestId()).append("steamids", r.getSteamIds()).append("rank", r.getRank()).append("maps", r.getMaps()).append("groupsize", groupSize);
			
			pendingCol.insert(dbObject);
		}
	}
	
	/**
	 * Drops all collections and rebuilds them.
	 */
	public void clearDatabase(){
		pendingCol.drop();
		DBObject options = BasicDBObjectBuilder.start().add("capped", false).get();
		db.createCollection("pending", options);
		
		allocatedCol.drop();
		options = BasicDBObjectBuilder.start().add("capped", false).get();
		db.createCollection("allocated", options);

		matchedCol.drop();
		options = BasicDBObjectBuilder.start().add("capped", false).get();
		db.createCollection("matched", options);
	}
	
	/**
	 * Gets the amount of requests in every collection of the database and
	 * passes that information to the Generator UI.
	 */
	public void updateCount(){
		p = pendingCol.count();
		a = allocatedCol.count();
		m = matchedCol.count();
		
		GeneratorUI.pendingCount = p;
		GeneratorUI.allocatedCount = a;
		GeneratorUI.matchedCount = m;
		
		GeneratorUI.sentAmount = p + a + m;
	}
	
	/**
	 * Uses findOne() and removes that request from the allocated collection to
	 * simulate a cancel action from the user.
	 */
	public void removeAllocated(){
		DBObject dbo = allocatedCol.findOne();
		if(dbo != null){
			allocatedCol.remove(dbo);
		}
	}
	
	/**
	 * Used for a not-so realistic simulation of the matchmaking system by
	 * having randomly generated requests sent to the database at a random
	 * interval between 1 and 5 seconds. Sends either 1 or 2 requests a time.
	 */
	@Override
	public void run() {
		while(true){
			try {
				Thread.sleep(100);
			} catch (InterruptedException e2) {
				e2.printStackTrace();
			}
			
			while(GeneratorUI.getSimulatingFlag() == true){
				sendRequests(1 + (int)(Math.random() * ((2 - 1) + 1)));
				
				try {
					Thread.sleep((1 + (int)(Math.random() * ((5 - 1) + 1)) * 1000));
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	}

}
