package com.csreach.connectivity;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Iterator;

import com.csreach.algorithm.Matchfinder;
import com.csreach.formats.Constants;
import com.csreach.formats.Request;
import com.mongodb.BasicDBObject;
import com.mongodb.DB;
import com.mongodb.DBCollection;
import com.mongodb.DBCursor;
import com.mongodb.DBObject;
import com.mongodb.Mongo;
import com.mongodb.MongoURI;

public class Distributor implements Runnable{
	private Mongo mongoClient;
	private DB db;
	private DBCollection pendingCol;
	private DBCollection allocatedCol;
	private DBObject dbo;
	private DBCursor cursor;
	
	private static ArrayList<Matchfinder> matchfinders;
	
	public Distributor(){
		matchfinders = new ArrayList<Matchfinder>();
		
		try {
			// Connect with MongoDB that holds the requests
			mongoClient = Mongo.Holder.singleton().connect(new MongoURI("mongodb://" + Constants.ADDRESS));
			
			// We will be using the csreach database
			db = mongoClient.getDB("csreach");
			
			// Create a reference to the collections we will be using
			pendingCol = db.getCollection("pending");
			allocatedCol = db.getCollection("allocated");
		} catch (UnknownHostException uhe) {
			System.err.println("Failed to establish a connection with MongoDB");
		}
	}
	
	/**
	 * Continuously searches for requests in the pending collection that have a
	 * rank that is not yet covered by a Matchfinder. If one such request is
	 * found, a new Matchfinder will be made to find proper contenders for a match.
	 */
	@Override
	public void run() {
		int interval = 1000;
		
		while(true){
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			
			// Don't do anything unless the database is filled with pending requests
			while(pendingCol.count() > 0){
				cursor = pendingCol.find(new BasicDBObject("rank", new BasicDBObject("$nin", getCoveredRanks())));
				
				// Iterate through the results of the query
				while(cursor.hasNext()){
					dbo = cursor.next(); // Refer to the current object as dbo
					
					// Make sure there isn't already a Matchfinder that is covering this rank
					if(!isCovered(Integer.valueOf(dbo.get("rank").toString()))){
						// Move it from the pending collection to the allocated collection, to ensure that it won't be reused by Matchfinders
						pendingCol.remove(dbo);
						allocatedCol.insert(dbo);
						
						// Make a new instance of Request to be passed to the Matchfinder
						Request request = Request.fromDBObject(dbo);
						
						// Create a new Matchfinder and start it in a new thread immediately
						Matchfinder mf = new Matchfinder(request);
						new Thread(mf).start();
						
						// Add the Matchfinder to the matchfinders ArrayList to be able to keep track of it
						matchfinders.add(mf);
					}
				}
				
				if(pendingCol.count() > 500)
					interval = 1;
				else
					interval = (int)(500 - pendingCol.count() + 1);
				
				try {
					Thread.sleep(interval);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	}
	
	/**
	 * Removes the specified Matchfinder from the Matchfinder ArrayList.
	 * 
	 * @param matchfinder to be removed
	 */
	public static void removeMatchfinder(Matchfinder matchfinder){
		matchfinders.remove(matchfinder);
	}
	
	/**
	 * Check whether or not a certain rank is being covered by a Matchfinder. In
	 * doing so, you prevent separate Matchfinders from stealing each others
	 * potential requests.
	 * 
	 * TODO: Check rank range (rank >= mf.getMatchfinderRank() - 50 && rank <= mf.getMatchfinderRank() + 50)
	 * 
	 * @param rank to be looked up
	 * @return true if it is already being covered by a Matchfinder, returns false if not
	 */
	public boolean isCovered(int rank){
		// Prevents concurrent modification
		ArrayList<Matchfinder> temp = new ArrayList<Matchfinder>();
		temp.addAll(matchfinders);
		
		// Iterate through the array and make sure it isn't being removed in the
		// meantime by doing a null compare
		Iterator<Matchfinder> it = temp.iterator();
		while(it.hasNext()){
			Matchfinder mf = it.next();
			
			if(mf != null){
				if(rank == mf.getMatchfinderRank())
					return true;
			}
			
		}
		
		return false;
	}
	
	/**
	 * Get all the ranks that are being covered by the Matchfinders.
	 * 
	 * @return int[] with all ranks that are covered by Matchfinders
	 */
	public int[] getCoveredRanks(){
		int[] ranks = new int[matchfinders.size()];
		for(int i = 0; i < matchfinders.size(); i++){
			ranks[i] = matchfinders.get(i).getMatchfinderRank();
		}
		
		return ranks;
	}
	
}
