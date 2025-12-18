# Usage

Create full JAR:
`mvn compile assembly:single`
With default configuration, the file will be `./target/tbp-0.1-jar-with-dependencies.jar`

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
