package com.csreach.elo;

public class Player {
	private int id;
	private float rating;
	
	public Player(float elo){
		id = (int)((System.currentTimeMillis() / 10000) + (1000 + (int)(Math.random() * 4001)));
		this.rating = elo;
	}
	
	public int getId(){
		return id;
	}
	
	public float getRating(){
		return rating;
	}
	
	public void setRating(float rating){
		this.rating = rating;
	}
	
	public String toString(){
		return "ID: " + id + "\t | ELO: " + rating;
	}

}
