package com.csreach.pool.resources;

import com.csreach.ui.generator.GeneratorUI;

public class Main {
	
	public static void main(String[] args){
		new Thread(new GeneratorUI()).start();
	}

}
