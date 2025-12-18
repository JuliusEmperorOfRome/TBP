# Usage

Start the game:
`$ mvn compile exec:java`

Create a new level:
`$ mvn compile exec:java -Dexec.args="create FILE"`

Edit an existing level:
`$ mvn compile exec:java -Dexec.args="edit FILE"`

Play a level from file:
`$ mvn compile exec:java -Dexec.args="play FILE"`

Run script in level file:
`$ mvn compile exec:java -Dexec.args="script SCRIPTFILE LEVELFILE"`
