package com.csreach.formats;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

public class Match {
	private ArrayList<Request> teamOne;
	private ArrayList<Request> teamTwo;
	
	private int matchId;
	private String map;
	
	public Match(ArrayList<Request> teamOne, ArrayList<Request> teamTwo){
		this.teamOne = teamOne;
		this.teamTwo = teamTwo;
		
		matchId = Constants.matchIdCounter++;
		
		// Pick a suitable map for this match
		ArrayList<String> mutualMaps = new ArrayList<String>();
		ArrayList<Request> team = new ArrayList<Request>();
		team.addAll(teamOne);
		team.addAll(teamTwo);
		HashMap<String, Integer> mapCount = new HashMap<String, Integer>(); // Key: name of the map, value: appearances of the map
		for(int i = 0; i < team.size(); i++){
			for(String map : team.get(i).getMaps()){
				Integer count = mapCount.get(map);
				mapCount.put(map, (count == null) ? 1 : count + 1);
			}
		}

		Set<String> keys = mapCount.keySet();
		Iterator<String> it = keys.iterator();
		int playerCount = team.size();
		for(int i = 0; i < mapCount.size(); i++){
			String map = it.next();
			if(mapCount.get(map).equals(playerCount)){
				mutualMaps.add(mapCount.keySet().toArray()[i].toString());
			}
		}
		
		map = mutualMaps.get(0 + (int)(Math.random() * (mutualMaps.size())));
		
//		toXML();
	}
	
	@SuppressWarnings("unused")
	public void toXML(){
		File file = new File(Constants.FOLDERPATH + matchId + ".xml");
		StringBuilder content = new StringBuilder();
		
		content.append("<match>");
		content.append("<gameinfo\r");
		content.append("matchid=\"" + matchId + "\"\r");
		content.append("map=\"" + map + "\" >\r");
		content.append("</gameinfo>\r");
		
		content.append("<teamone>\r");
		for(Request r : teamOne){
			content.append("<request\r");
			content.append("requestid=\"" + r.getRequestId() + "\"\r");
			
			content.append("steamids=\"");
			for(int i = 0; i < r.getSteamIds().length; i++){
				if(i == r.getSteamIds().length - 1)
					content.append(r.getSteamIds()[i]);
				else
					content.append(r.getSteamIds()[i] + ", ");
			}
			content.append("\"\r");
			
			content.append("rank=\"" + r.getRank() + "\"\r");
			
			content.append("maps=\"");
			for(int i = 0; i < r.getMaps().length; i++){
				if(i == r.getMaps().length - 1)
					content.append(r.getMaps()[i]);
				else
					content.append(r.getMaps()[i] + ", ");
			}
			content.append("\" >\r");
			
			content.append("</request>\r");
		}
		content.append("</teamone>\r");
		
		content.append("<teamtwo>\r");
		for(Request r : teamTwo){
			content.append("<request\r");
			content.append("requestid=\"" + r.getRequestId() + "\"\r");
			
			content.append("steamids=\"");
			for(int i = 0; i < r.getSteamIds().length; i++){
				if(i == r.getSteamIds().length - 1)
					content.append(r.getSteamIds()[i]);
				else
					content.append(r.getSteamIds()[i] + ", ");
			}
			content.append("\"\r");
			
			content.append("rank=\"" + r.getRank() + "\"\r");
			
			content.append("maps=\"");
			for(int i = 0; i < r.getMaps().length; i++){
				if(i == r.getMaps().length - 1)
					content.append(r.getMaps()[i]);
				else
					content.append(r.getMaps()[i] + ", ");
			}
			content.append("\" >\r");
			
			content.append("</request>\r");
		}
		content.append("</teamtwo>\r");
		
		content.append("</match>");
		
		PrintWriter writer;
		try {
			writer = new PrintWriter(Constants.FOLDERPATH + matchId + ".xml", "UTF-8");
			writer.println(content.toString());
			writer.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
	}
	
	public ArrayList<Request> getTeamOne(){
		return teamOne;
	}
	
	public ArrayList<Request> getTeamTwo(){
		return teamTwo;
	}
	
	public String toString(){
		StringBuilder sb = new StringBuilder();
		sb.append("Team one:\r");
		for(int i = 0; i < teamOne.size(); i++){
			sb.append(teamOne.get(i).toString() + "\r");
		}
		sb.append("Team two:\r");
		for(int i = 0; i < teamTwo.size(); i++){
			sb.append(teamTwo.get(i).toString() + "\r");
		}
		sb.append("------");
		
		return sb.toString();
	}

}
