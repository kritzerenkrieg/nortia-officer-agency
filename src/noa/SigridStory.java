package noa;

/** Sigrid's past, told in the office. Every topic has to be heard before she can be asked to join (E8). */
enum SigridStory {
	BACKGROUND("\"Who were you, before all this?\"",
		"\"Ever hear of the Wolf of Askonia?\" You have. One Diktat captain who took on whole raiding fleets alone and was gone "
			+ "before the wrecks cooled. \"Most people say the Wolf was propaganda,\" Sigrid says, staring at the door behind you.",
		"\"Half of it was,\" Sigrid says. \"The other half was me.\" Sigrid stares directly at your face, trying to see any "
			+ "reaction. \"Then they decommissioned me, and the Wolf is gone. I want nothing to do with the Diktat.\""),
	AGENCY("\"Why work at an agency?\"",
		"\"Because I still love being an officer.\" For the first time, something close to a smile. \"This is as close as I get "
			+ "without a ship.\"",
		"\"On this desk, I get to feel like I'm on the bridge. I see old comrades come through that door, and new cadets on their "
			+ "first contract. I hear their stories, and I find them a good captain. It's the best work I know.\""),
	SCAR("\"Which battle gave you the scar?\"",
		"She looks up, staring at the office ceiling. \"My last one. Our battlegroup went out after Charterist rebels. They "
			+ "were waiting for us. They had our course, our numbers, our codes.\"",
		"\"Someone in the Diktat gave it to them. All of our ships were destroyed or captured. I got this scar when my bridge "
			+ "was hit.\" Sigrid points to the scar on her face. Her expression is rather angry.",
		"\"We barely survived, and the Diktat blamed me for the loss and decommissioned me.\" She lowers her hand. \"They were my "
			+ "comrades, Captain. I lost them, and then I lost the cause we'd fought for.\"");

	static final String FIRST_QUESTION = "Ask about her scar and her military composure";
	static final String[] OPENING = {
		"You mention her scar, a thin pale line running from her brow down across her cheek. And there's the way she sits: "
			+ "slouched, chin on her fist, and the air around her is heavy.",
		"\"Most people stare at it, I know,\" Sigrid says. She studies you for a moment, then pushes the datapad aside. "
			+ "\"You've dealt straight with me, so go on. Ask.\"",
	};
	static final String RESUMED = "Sigrid sets the datapad aside again. \"Now, now, where were we?\"";
	static final String ALL_TOLD = "She falls silent, watching the ships come and go beyond the office window. It occurs to you "
		+ "that she misses it.";

	final String question;
	final String[] answer;

	SigridStory(String question, String... answer) {
		this.question = question;
		this.answer = answer;
	}
}
