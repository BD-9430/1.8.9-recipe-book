<div align="center">

<img src="logo.png" alt="Recipe Book 1.8.9 Logo" width="128" />

# Recipe Book 1.8.9

**Le Recipe Book vert de Minecraft 1.13+ en 1:1 pour Minecraft Forge 1.8.9**

*Toutes les recettes connues dès le départ — sans déblocage, sans notifications — côté client uniquement.*

![Minecraft 1.8.9](https://img.shields.io/badge/Minecraft-1.8.9-62B47A?style=flat-square&logo=minecraft&logoColor=white)
![Forge](https://img.shields.io/badge/Forge-11.15.1.2318-E07A38?style=flat-square)
![Side](https://img.shields.io/badge/Side-Client%20Only-3B82F6?style=flat-square)
![License](https://img.shields.io/badge/Status-1.0.0-brightgreen?style=flat-square)

</div>

---

## À propos

Vous jouez en **1.8.9** mais vous ne voulez pas vous passer du **Recipe Book vert** de Minecraft 1.13+ ?

**Recipe Book 1.8.9** est un backport **fidèle en 1:1** de l'apparence et du comportement du livre de recettes officiel : bouton vert, panneau latéral, onglets, recherche, pagination, filtre des recettes fabricables, placement au clic / Maj + clic, popup multi-recettes et aperçu fantôme.

> **Compatible solo et multijoueur vanilla** : le mod est **100 % côté client** (`clientSideOnly = true`, `acceptableRemoteVersions = "*"`). Aucun mod n'est requis côté serveur.

---

## Fonctionnalités

- **Apparence 1:1 de Minecraft 1.13**
  - Textures officielles `recipe_book.png` (147 × 166) et `recipe_button.png` (20 × 18).
  - Grille **5 × 4** (20 recettes par page), flèches de pagination `page/total`, onglets latéraux animés et infobulles natives.
- **Toutes les recettes connues dès le départ**
  - Aucun système de déblocage, aucune notification/toast.
- **Affichage intelligent selon votre inventaire**
  - **Fabricable** *(bordure grise)* : tous les ingrédients requis sont présents (inventaire + grille/slots d'entrée).
  - **Partielle / non fabricable** *(bordure rouge)* : au moins un ingrédient requis est présent, mais pas tous.
  - **Masquée** : aucun ingrédient requis n'est présent.
- **4 interfaces prises en charge**
  - **Inventaire joueur** (`GuiInventory`, grille 2×2)
  - **Table de craft** (`GuiCrafting`, grille 3×3)
  - **Four** (`GuiFurnace`, entrée → sortie)
  - **Alambic** (`GuiBrewingStand`, réactif + fioles)
- **Interactions complètes**
  - **Clic gauche** sur une recette fabricable : place **1 jeu** d'ingrédients (ou ajoute 1 jeu si la grille contient déjà cette recette).
  - **Maj + Clic gauche** : place le **maximum** de jeux possibles.
  - **Clic gauche** sur une recette partielle : affiche l'**aperçu fantôme** dans la grille (fond rouge translucide + item cyclant + voile blanc + infobulle au survol).
  - **Clic droit** sur un groupe de variantes : ouvre le sélecteur superposé (*« Right Click for more »*).
  - **Barre de recherche** : filtre par nom affiché ou nom non localisé ; la touche d'inventaire ne ferme pas l'interface pendant la saisie.
  - **Bouton filtre** : bascule entre toutes les recettes affichables et uniquement celles fabricables / à cuire / préparables.
- **Localisation** : Français (`fr_FR`) et Anglais (`en_US`).

---

## Contrôles

| Action | Effet |
| --- | --- |
| Clic sur le **livre vert** | Ouvre / ferme le panneau Recipe Book |
| **Clic gauche** *(recette fabricable)* | Place 1 jeu d'ingrédients dans les slots |
| **Maj + Clic gauche** *(recette fabricable)* | Place le maximum de jeux possibles |
| **Clic gauche** *(recette non fabricable)* | Affiche l'aperçu fantôme des ingrédients manquants |
| **Clic droit** *(recette groupée)* | Ouvre la popup de sélection des variantes |
| **Barre de recherche** | Filtre en temps réel (désactive la fermeture par touche d'inventaire) |
| **Bouton filtre** | Affiche tout / uniquement les recettes fabricables |
| **Flèches `<` `>`** | Change de page |

---

## Installation

1. Installez **Minecraft Forge 1.8.9** *(testé avec `1.8.9-11.15.1.2318`)*.
2. Téléchargez `recipebook-1.8.9-1.0.0.jar`.
3. Placez le fichier `.jar` dans votre dossier `.minecraft/mods/`.
4. Lancez Minecraft avec le profil **Forge 1.8.9**.

> Aucune dépendance supplémentaire n'est requise.

---

## Écarts inévitables / notes techniques

Par souci de transparence, voici les seules différences impossibles à éviter vis-à-vis de Minecraft 1.13+ :

1. **Alambic (`GuiBrewingStand`)** : Minecraft 1.13+ (et les versions suivantes) ne propose **pas** de Recipe Book dans l'alambic. Le même panneau 1:1 et le même bouton vert y ont été ajoutés pour répondre au cahier des charges :
   - Position du bouton : `(guiLeft + 14, height / 2 - 49)`.
   - Onglets : *Recherche*, *Potions*, *Potions jetables*, *Modificateurs*.
   - Recettes générées dynamiquement à partir de `PotionHelper.applyIngredient` de la 1.8.9 *(sans poudre de Blaze comme combustible, inexistante en 1.8.9)*.
   - Bouton filtre : réutilise le sprite générique du livre avec l'infobulle `Potions préparables` / `Showing brewable`.
2. **Placement en multijoueur vanilla** : le paquet `CPacketPlaceRecipe` n'existe pas en 1.8.9. Le placement est réalisé côté client via une séquence de `windowClick` compatible solo et serveurs vanilla.
3. **Effets de potion actifs dans l'inventaire** : lorsque le livre est ouvert dans `GuiInventory`, il pilote `guiLeft` pour éviter tout chevauchement entre le livre et l'inventaire.
4. **Regroupement et onglets** : sans les tags/groupes JSON de recettes de la 1.13+, les variantes sont regroupées par identifiant d'item et classées via les `CreativeTabs` et classes d'items de la 1.8.9.

---

## Compiler depuis les sources

### Prérequis
- **JDK 8** (ex. `tools/jdk8/jdk8u514-b01`)

### Commande (Windows PowerShell)

```powershell
$env:JAVA_HOME = "d:\dev\1.8.9-recipe-book\tools\jdk8\jdk8u514-b01"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat --no-daemon build
```

Le `.jar` compilé et réobfusqué est généré dans :
`build/libs/recipebook-1.8.9-1.0.0.jar`

---

## Architecture

Le projet sépare la logique générique de la couche spécifique à Forge 1.8.9 afin de faciliter un éventuel portage vers d'autres versions pré-1.12 :

```text
src/main/java/io/github/recipebook/
├── core/                         # Modèle générique indépendant de la version
│   ├── RecipeBookType.java       # Types d'interfaces (INVENTORY, CRAFTING, FURNACE, BREWING)
│   ├── RecipeBookTab.java        # Onglets par interface
│   ├── RecipeBookState.java      # État ouvert/fermé, filtre actif, onglet sélectionné
│   └── RecipeVisibility.java     # HIDDEN / PARTIAL / CRAFTABLE
└── mc189/                        # Implémentation Minecraft Forge 1.8.9
    ├── RecipeBookMod.java        # Point d'entrée @Mod et interception GuiOpenEvent
    ├── RecipeCatalog189.java     # Indexation Crafting / Furnace / Brewing
    ├── BrewingRecipes189.java    # Génération BFS des recettes d'alambic (PotionHelper)
    ├── RecipeEntry189.java       # Représentation unifiée d'une recette
    ├── RecipeGroup189.java       # Groupe de variantes (bouton cyclant / overlay)
    ├── RecipeMatcher189.java     # Évaluation stricte de visibilité et fabricabilité
    ├── SlotPlacer189.java        # Placement clic / Maj+clic via windowClick
    ├── GhostRecipeRenderer.java  # Rendu de l'aperçu fantôme
    ├── RecipeBookWidget.java     # Panneau principal 147×166
    ├── RecipeTabWidget.java      # Onglets latéraux
    ├── RecipeButtonWidget.java   # Boutons de recette 25×25
    ├── RecipeOverlay.java        # Popup multi-recettes au clic droit
    ├── GreenRecipeButton.java    # Bouton vert 20×18
    ├── RecipeBookTextures.java   # Références aux textures GUI
    ├── GuiInventoryRecipeBook.java
    ├── GuiCraftingRecipeBook.java
    ├── GuiFurnaceRecipeBook.java
    └── GuiBrewingStandRecipeBook.java
```

---

## Crédits

- Inspiré du Recipe Book officiel de Minecraft 1.13+ (textures GUI de référence `recipe_book.png` et `recipe_button.png`).
- Développé avec **Minecraft Forge 1.8.9** et **ForgeGradle 2.1**.
