package noa;

/** Sigrid's past, told in the office. Every topic has to be heard before she can be asked to join (E8). */
enum SigridStory {
	BACKGROUND("\"Who were you, before all this?\"",
		"\"Ever hear of the Ghost of Askonia?\" You have. Every spacer has. One Diktat captain who took on whole raiding "
			+ "fleets alone and was gone before the wrecks cooled. Most people say the Ghost was propaganda.",
		"\"Half of it was,\" Sigrid says. \"The other half was me. Then they decommissioned me, and the Ghost never existed. "
			+ "I want nothing to do with the Diktat. Not anymore.\""),
	AGENCY("\"Why work at an agency?\"",
		"\"Because I still love being an officer.\" For the first time, something close to a smile. \"This is as close as I get "
			+ "without a ship.\"",
		"\"I like working with officers. Old comrades come through that door, and new bloods on their first contract. I hear "
			+ "their stories, and I find them a good captain. It's the best work I know.\""),
	SCAR("\"Which battle gave you the scar?\"",
		"She touches the line running down her face. \"My last one. Our battlegroup went out after Charterist rebels. They "
			+ "were waiting for us. They had our course, our numbers, our codes.\"",
		"\"Dolos Macario gave it to them. The navy loved its Ghost, and he doesn't like officers who are loved. All of our "
			+ "ships were destroyed or captured. This is from when my bridge was hit.\"",
		"\"I made it home, and they blamed me for the loss and decommissioned me.\" She lowers her hand. \"They were my comrades, "
			+ "Captain. I lost them, and then I lost the cause we'd fought for.\"");

	static final String FIRST_QUESTION = "Ask about her scar and her military composure";
	static final String[] OPENING = {
		"You mention that she doesn't look like a clerk. There's the scar, a thin pale line running from her brow down across "
			+ "her cheek. And there's the way she sits: slouched, chin on her fist, and still somehow at attention.",
		"\"Most people stare at it and then ask about prices,\" Sigrid says. She studies you for a moment, then pushes "
			+ "the datapad aside. \"You've dealt straight with me, so go on. Ask.\"",
	};
	static final String RESUMED = "Sigrid sets the datapad aside again. \"Where were we?\"";
	static final String ALL_TOLD = "She falls silent, watching the ships come and go beyond the window a little longer than she "
		+ "needs to. It occurs to you that she misses it.";

	final String question;
	final String[] answer;

	SigridStory(String question, String... answer) {
		this.question = question;
		this.answer = answer;
	}
}
