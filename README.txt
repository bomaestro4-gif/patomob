PATO MOB  -  Mod Fabric 1.21.1

COMPILAR
  1) Copia aquí gradlew, gradlew.bat y la carpeta gradle/ de la plantilla oficial
     https://github.com/FabricMC/fabric-example-mod  (rama 1.21)
     (o ejecuta "gradle wrapper --gradle-version 8.10" si ya tienes Gradle).
  2) Necesitas JDK 21.
  3) ./gradlew build   ->   build/libs/patomob-1.0.0.jar

USO
  - Ponlo en mods/ junto a Fabric API y el mod mcextremo3 (de ahí sale el item minecoin).
  - Huevo generador: pestaña "Huevos generadores".  /summon patomob:duck
  - Drop: data/patomob/loot_table/entities/duck.json  (solo mcextremo3:minecoin)
