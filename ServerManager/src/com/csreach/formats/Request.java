package com.csreach.formats;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;

/**
 * A class representation of a request. Implements several methods for getting
 * the desired information of this request.
 */
public class Request{
	private int requestId;
	private int rank;
	private int[] steamIds;
	private String[] maps;
	
	public Request(int requestId, int rank, int[] steamIds, String[] maps){
		this.requestId = requestId;
		this.rank = rank;
		this.steamIds = steamIds;
		this.maps = maps;
	}
	
	public int getRequestId(){
		return requestId;
	}

	public int getRank() {
		return rank;
	}

	public int[] getSteamIds() {
		return steamIds;
	}

	public String[] getMaps() {
		return maps;
	}
	
	public String toString(){
		String steamIdsString = "";
		for(int i = 0; i < steamIds.length; i++){
			if(i == steamIds.length - 1)
				steamIdsString += steamIds[i];
			else
				steamIdsString += steamIds[i] + ", ";
		}
		
		String mapsString = "";
		for(int i = 0; i < maps.length; i++){
			if(i == maps.length - 1)
				mapsString += maps[i];
			else
				mapsString += maps[i] + ", ";
		}
		
		return "Request ID: " + requestId + " | Rank: " + rank + " | Steam IDs: " + steamIdsString + " | Maps: " + mapsString;
	}
	
	public static DBObject toDBObject(Request request){
		return new BasicDBObject("requestid", request.getRequestId()).append("steamids", request.getSteamIds()).append("rank", request.getRank()).append("maps", request.getMaps());
	}
	
	public static Request fromDBObject(DBObject dbo){
		int requestid = Integer.valueOf(dbo.get("requestid").toString());
		
		int rank = Integer.valueOf(dbo.get("rank").toString());
		
		String[] steamidsString = dbo.get("steamids").toString().replace("[", "").replace("]", "").replaceAll(" ", "").split(",");
		int[] steamids = new int[steamidsString.length];
		for(int j = 0; j < steamidsString.length; j++){
			steamids[j] = Integer.valueOf(steamidsString[j]);
		}
		
		String[] maps = dbo.get("maps").toString().replace("[", "").replace("]", "").replaceAll("\"", "").replaceAll(" ", "").split(",");
		
		return new Request(requestid, rank, steamids, maps);
	}

}
