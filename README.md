<img width="1376" height="705" alt="Curious Logo" src="https://github.com/user-attachments/assets/75b39d85-fc8e-48a6-ae97-87da48b2d6be" />

# curious-caretaker

Curious Caretaker is a 2D puzzle RPG developed in JavaFX for the SE220 Object-Oriented Programming II course. Players guide an alien across troubled dimensions using item-management mechanics: sorting phishing data in a corrupted robot, navigating oil hazards to recycle waste and revive plants, and delivering medical supplies to patients in a clinic to restore each world.

------------------------------------------------------------------------------------------------------------------------------------------

# Features & Gameplay

The game uses an extensible entity-based architecture where core interaction loops are reused across three distinct levels:

* Cybersecurity Level: Intercept and sort phishing malware from safe data blocks to cleanse a corrupted mainframe.
* Sustainability Level: Dodge static oil hazards while gathering recyclable waste and transporting water to wilted plants.
* Healthcare Level: Evaluate symptomatic patients in a crowded clinic and match them with correct medical supplies.


# Tech Stack

* Language: Java 17+
* Framework: JavaFX (Canvas API, AnimationTimer)
* Design Pattern: Object-Oriented Entity Component Design


# Rough Project Structure (to be edited)

```
src/
├── Main.java               # Primary window / stage
├── InputHandler.java       # Key listener for movement and player actions
├── Level.java              # Core level rendering and collision processing
├── DialogueManager.java    # Handles conversation text and the dialogue box
└── entities/
    ├── Player.java     # Movement, directional sprites, and inventory state
    ├── Item.java       # Pickable item blueprints
    ├── DropZone.java   # Delivery targets and interaction resolution
    └── Hazard.java     # Static environment obstacles
