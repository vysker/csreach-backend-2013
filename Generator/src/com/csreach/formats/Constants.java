package com.csreach.formats;

public class Constants {
	// Address used to connect with MongoDB
	public static final String ADDRESS = "127.0.0.1";
	// All the available maps. Used when picking a random map within the generator
	public static final String[] MAPLIST = new String[]{ "dust", "office", "aztec", "militia", "inferno", "italy", "nuke" };
	
	public static int steamIdCounter = 0;
	public static int requestIdCounter = 0;
}
