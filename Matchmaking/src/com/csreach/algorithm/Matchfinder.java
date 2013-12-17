package com.csreach.algorithm;

import java.awt.GridLayout;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.csreach.connectivity.Distributor;
import com.csreach.formats.Constants;
import com.csreach.formats.Request;
import com.csreach.ui.matchmaking.MatchmakingUI;
import com.mongodb.BasicDBObject;
import com.mongodb.DB;
import com.mongodb.DBCollection;
import com.mongodb.DBCursor;
import com.mongodb.DBObject;
import com.mongodb.Mongo;
import com.mongodb.MongoURI;

public class Matchfinder implements Runnable{
	private ArrayList<Request> teamOne;
	private ArrayList<Request> teamTwo;
	
	private int rank;
	private String[] maps;
	private int interval = 500;
	
	private Mongo mongoClient;
	private DB db;
	private DBCollection pendingCol;
	private DBCollection allocatedCol;
	private DBCollection matchedCol;
	private DBCursor cursor;
	private DBObject dbObject;
	private BasicDBObject query;
	
	private JPanel panel;
	private JPanel jTeamOne;
	private JPanel jTeamTwo;
	
	/**
	 * Default constructor that sets up a connection with the database and the
	 * required fields.
	 * 
	 * @param initial
	 *            request that will function as a starting point in its search
	 *            for contenders
	 */
	public Matchfinder(Request initial){
		teamOne = new ArrayList<Request>();
		teamTwo = new ArrayList<Request>();
		
		// Add the request that was given to this Matchfinder to team one, by means of a starting point
		teamOne.add(initial);
		
		// The contenders that we will be looking for need a similar rank and a mutual map choice.
		// These variables will function as comparison in the queries.
		maps = initial.getMaps();
		rank = initial.getRank();
		
		try {
			// Connect with MongoDB that holds the requests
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
		
		jTeamOne = new JPanel();
		jTeamOne.setLayout(new BoxLayout(jTeamOne, BoxLayout.Y_AXIS));
		jTeamOne.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Team One"), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		jTeamOne.add(new JTextField(initial.toString()));
		jTeamTwo = new JPanel();
		jTeamTwo.setLayout(new BoxLayout(jTeamTwo, BoxLayout.Y_AXIS));
		jTeamTwo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Team Two"), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		
		panel = new JPanel(new GridLayout(2, 1));
		panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Matchfinder (rank " + rank + ")"), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		panel.add(jTeamOne);
		panel.add(jTeamTwo);

		MatchmakingUI.addComponent(panel);
		MatchmakingUI.updateUI();
	}
	
	/**
	 * Keeps on looping until it finds suitable contenders for each team. When
	 * both teams have finally been assembled, the Matchfinder will remove the
	 * requests from the allocated collection in MongoDB, remove itself from the
	 * matchfinders ArrayList in the Distributor and then shut itself down.
	 */
	@Override
	public void run() {
		int groupSize = countPlayers(teamOne);
		
		while(countPlayers(teamOne, teamTwo) < 10){
			while(countPlayers(teamTwo) < countPlayers(teamOne)){
				query = new BasicDBObject("maps", new BasicDBObject("$in", getMutualMaps(teamOne, teamTwo))).append("rank", rank).append("groupsize", groupSize);
				
				cursor = pendingCol.find(query);
				if(cursor.hasNext()){
					DBObject dbo = cursor.next(); // Refer to the current object as dbo
					cursor.close();

					// Move it from the pending collection to the allocated collection, to ensure that it won't be reused by other Matchfinders
					pendingCol.remove(dbo);
					allocatedCol.insert(dbo);

					// Make a new instance of Request to be added to team one
					Request next = Request.fromDBObject(dbo);
					teamTwo.add(next);

					// Update the UI
					jTeamTwo.add(new JTextField(next.toString()));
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
			
			while(countPlayers(teamOne) < 5){
				query = new BasicDBObject("maps", new BasicDBObject("$in", getMutualMaps(teamOne, teamTwo))).append("rank", rank).append("groupsize", new BasicDBObject("$lte", 5 - countPlayers(teamOne)));

				cursor = pendingCol.find(query);
				if(cursor.hasNext()){
					DBObject dbo = cursor.next(); // Refer to the current object as dbo
					cursor.close();

					// Make a new instance of Request to be added to team one
					Request next = Request.fromDBObject(dbo);
						// Move it from the pending collection to the allocated collection, to ensure that it won't be reused by other Matchfinders
						pendingCol.remove(dbo);
						allocatedCol.insert(dbo);
						
						teamOne.add(next);
						
						// Update the UI
						jTeamOne.add(new JTextField(next.toString()));
						
						// The next query will use this groupSize
						groupSize = next.getSteamIds().length;
						
						// Only add a single request. In doing so, team two will try to add a similar request
						break;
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
			
			// Make sure that the requests that were used by this matchfinder are still in the matchmaking queue
			ensureActivity();
		}
		
		// Determine a map to be played in the match
		ArrayList<String> mapCandidates = getMutualMaps(teamOne, teamTwo);
		String map = mapCandidates.get(0 + (int)(Math.random() * ((mapCandidates.size() - 0))));
		
		// Create a match object, which will hold the information of the match
		BasicDBObject match = new BasicDBObject("matchid", (int)(System.currentTimeMillis() + (1000 + (int)(Math.random() * ((5000 - 1000) + 1))))).append("map", map).append("teamone", null).append("teamtwo", null);
		
		DBObject[] mTeamOne = new BasicDBObject[teamOne.size()]; // Team that will be attached to the match object
		// Removes the requests involved from the database and attaches them to team one
		for(int i = 0; i < teamOne.size(); i++){
			query = new BasicDBObject("requestid", teamOne.get(i).getRequestId()); // Look for the request that was used in this team
			allocatedCol.findAndRemove(query); // Remove it from the 'allocated' collection
			
			mTeamOne[i] = Request.toDBObject(teamOne.get(i));// Add the request to the match object
		}

		DBObject[] mTeamTwo = new BasicDBObject[teamTwo.size()]; // Team that will be attached to the match object
		// Removes the requests involved from the database and attaches them to team two
		for(int i = 0; i < teamTwo.size(); i++){
			query = new BasicDBObject("requestid", teamTwo.get(i).getRequestId()); // Look for the request that was used in this team
			allocatedCol.findAndRemove(query);// Remove it from the 'allocated' collection
			
			mTeamTwo[i] = Request.toDBObject(teamTwo.get(i));// Add the request to the match object
		}
		
		match.append("teamone", mTeamOne); // Add team one to the match object
		match.append("teamtwo", mTeamTwo); // Add team two to the match object
		matchedCol.insert(match); // Insert the match into the 'matched' collection
		
		Distributor.removeMatchfinder(this);
		MatchmakingUI.removeComponent(panel);
	}

	/**
	 * If a request cancelled its search it will be removed from the team.
	 * 
	 * @param team to be checked for inactivity
	 * @return updated team
	 */
	private void ensureActivity(){
		jTeamOne.removeAll();
		jTeamTwo.removeAll();
		
		Iterator<Request> it = teamOne.iterator();
		while(it.hasNext()){
			Request r = it.next();
			
			query = new BasicDBObject("requestid", r.getRequestId());

			cursor = allocatedCol.find(query);
			if(cursor.count() == 0){
				it.remove();
			} else{
				jTeamOne.add(new JTextField(r.toString()));
			}
			cursor.close();
		}
		
		it = teamTwo.iterator();
		while(it.hasNext()){
			Request r = it.next();
			
			query = new BasicDBObject("requestid", r.getRequestId());

			cursor = allocatedCol.find(query);
			if(cursor.count() == 0){
				it.remove();
			} else{
				jTeamTwo.add(new JTextField(r.toString()));
			}
			cursor.close();
		}
		
		MatchmakingUI.updateUI();
	}
	
	/**
	 * Compares the maps of the request you are trying to add to the team.
	 * Returns an ArrayList of maps that all the players have mutually chosen.
	 * 
	 * @param team of which the mutual maps will be returned
	 * @return mutual maps
	 */
	private ArrayList<String> getMutualMaps(ArrayList<Request> team){
		HashMap<String, Integer> mapCount = new HashMap<String, Integer>(); // Key: name of the map, value: amount of appearances of the map
		for(int i = 0; i < team.size(); i++){
			for(String map : team.get(i).getMaps()){
				Integer count = mapCount.get(map);
				mapCount.put(map, (count == null) ? 1 : count + 1);
			}
		}
		
		ArrayList<String> mutualMaps = new ArrayList<String>();
		
		Iterator<String> it = mapCount.keySet().iterator();
		int playerCount = team.size();
		for(Integer value : mapCount.values()){
			String map = it.next();
			
			if(value == playerCount){
				mutualMaps.add(map);
			}
		}
		
		return mutualMaps;
	}
	
	/**
	 * Same as hasSameMap(ArrayList{@code<Request>} team), but checks two separate teams as a whole
	 * @see hasSameMap(ArrayList{@code<Request>} team)
	 */
	private ArrayList<String> getMutualMaps(ArrayList<Request> teamOne, ArrayList<Request> teamTwo){
		ArrayList<Request> team = new ArrayList<Request>();
		team.addAll(teamOne);
		team.addAll(teamTwo);
		
		HashMap<String, Integer> mapCount = new HashMap<String, Integer>(); // Key: name of the map, value: amount of appearances of the map
		for(int i = 0; i < team.size(); i++){
			for(String map : team.get(i).getMaps()){
				Integer count = mapCount.get(map);
				mapCount.put(map, (count == null) ? 1 : count + 1);
			}
		}
		
		ArrayList<String> mutualMaps = new ArrayList<String>();
		
		Iterator<String> it = mapCount.keySet().iterator();
		int playerCount = team.size();
		for(Integer value : mapCount.values()){
			String map = it.next();
			
			if(value == playerCount){
				mutualMaps.add(map);
			}
		}
		
		return mutualMaps;
	}
	
	/**
	 * Counts the amount of players in the provided list of requests
	 * 
	 * @param requests
	 * @return int - total amount of players in the list of requests
	 */
	private int countPlayers(ArrayList<Request> requests){
		int count = 0;
		for(int i = 0; i < requests.size(); i++){
			count += requests.get(i).getSteamIds().length;
		}
		
		return count;
	}
	
	/**
	 * Counts the amount of players in the provided lists of requests
	 * 
	 * @param requests
	 * @return int - total amount of players in the list of requests
	 */
	private int countPlayers(ArrayList<Request> requests, ArrayList<Request> requests2){
		int count = 0;
		for(int i = 0; i < requests.size(); i++){
			count += requests.get(i).getSteamIds().length;
		}
		for(int i = 0; i < requests2.size(); i++){
			count += requests2.get(i).getSteamIds().length;
		}
		
		return count;
	}
	
	/**
	 * Indicates the rank of the players this Matchfinder is finding a suitable match for.
	 * 
	 * @return average rank that the initial request had
	 */
	public int getMatchfinderRank() {
		return rank;
	}

}
