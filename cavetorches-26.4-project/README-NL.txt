CAVE TORCHES - Minecraft 26.4 / Fabric

Vereisten
- Minecraft 26.4
- Fabric Loader 0.20.1 of nieuwer
- Fabric API 0.169.3+26.4
- Java JDK 25
- Gradle 9.8 (of gebruik de meegeleverde wrapper als je die toevoegt)

Compileren
1. Pak de volledige projectmap uit.
2. Open de map in IntelliJ IDEA of VS Code met de Java- en Gradle-extensies.
3. Zorg dat Gradle met JDK 25 draait.
4. Voer in de projectmap uit:
   gradle build
5. De gebouwde mod staat normaal in:
   build/libs/cavetorches-1.1.0.jar

Gebruik
- /cavetorches       gebruikt de standaardradius van 32 blokken
- /cavetorches 64    gebruikt een radius van 64 blokken
- toegestane radius: 4 t/m 128

Opmerking
Dit project is opnieuw opgebouwd op basis van de bytecode van de aangeleverde
Cave Torches 1.0.0.jar. De functionaliteit en de zichtbare commandoberichten
zijn behouden. De 26.4-commandoregistratie gebruikt IntegerArgument in plaats
van Brigadier IntegerArgumentType.

De broncode is voorbereid voor 26.4, maar is in deze omgeving niet tegen de
Minecraft 26.4 dependencies gecompileerd of in-game getest. Als Gradle een
compileerfout meldt, stuur dan de volledige foutmelding mee.
