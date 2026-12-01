# Salle d'arcade en Java (Swing)

Version Java de la salle d'arcade, réalisée dans le cours « L'approche objet » (Université de Bordeaux, M2 ISE).
Auteurs : Meryeme EL JANATI, Malek Mbarek. Enseignant : Mr. Laurent Oyhenart.

## Contenu
- `Pong/` : TP1, le jeu Pong seul (MVC : Entity, Pong, View, Controller).
- `spaceinvaders/` : TP2, le jeu Space Invaders (modèle observable, vue Swing qui observe, contrôleur clavier).
- `arcade/` : la salle d'arcade complète. Une classe mère `Game`, les jeux `Pong` et `SpaceInvaders` qui en héritent, une fabrique `GameFactory` qui crée le jeu choisi, `View` (Swing, patron Observer) et `Controller` (clavier).

## Compiler et lancer (exemple pour `arcade`)
Il faut un JDK installé.

    cd arcade
    javac *.java
    java Main

Même démarche dans `Pong/` et `spaceinvaders/`. Les images (`.png`) doivent rester à côté des fichiers `.java`.

## Suite du projet
Le même modèle objet a été porté en C++ sur carte STM32H747I-DISCO :
- `arcade-stm32-boucle-unique` (sans FreeRTOS)
- `arcade-stm32-freertos` (trois tâches FreeRTOS)
