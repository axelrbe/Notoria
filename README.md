# Notoria 🎮

NoteApp est une application Android moderne conçue pour gérer vos notes et suivre vos jeux préférés. L'application utilise les dernières technologies de développement Android pour offrir une expérience fluide et performante.

## 🚀 Fonctionnalités

- **Gestion de Jeux :** Ajoutez, modifiez et organisez vos jeux (basé sur le modèle `Game`).
- **Notes Personnalisées :** Prenez des notes détaillées pour ne rien oublier de vos sessions de jeu.
- **Synchronisation Cloud :** Intégration avec Firebase pour la persistance des données (optionnel).
- **Interface Moderne :** Interface utilisateur intuitive respectant les principes du Material Design.

## 🛠 Technologies utilisées

- **Langage :** [Kotlin](https://kotlinlang.org/)
- **Build System :** Gradle Kotlin DSL (.kts)
- **Architecture :** MVVM (Model-View-ViewModel)
- **Backend :** Firebase (Google Services)
- **Sécurité :** R8/ProGuard pour l'optimisation et l'offuscation du code.

## 📦 Installation et Configuration

Pour cloner et exécuter ce projet localement, vous devez suivre ces étapes :

### 1. Cloner le projet

### 2. Configuration Firebase (Requis)
Pour des raisons de sécurité, le fichier `google-services.json` n'est pas inclus dans ce dépôt. Pour faire fonctionner l'application :
1. Allez sur la [Console Firebase](https://console.firebase.google.com/).
2. Créez un nouveau projet "NoteApp".
3. Ajoutez une application Android avec le nom de package `com.androidapp.noteapp`.
4. Téléchargez le fichier `google-services.json`.
5. Placez-le dans le répertoire : `NoteApp/app/`.

### 3. Build & Run
Ouvrez le projet dans **Android Studio** (Ladybug ou plus récent), attendez la synchronisation Gradle et lancez l'application sur un émulateur ou un appareil physique.

## 🛡️ Sécurité

Les clés d'API et les fichiers de configuration sensibles sont ignorés via `.gitignore`. Assurez-vous de ne jamais commiter vos propres clés de signature (`keystore`) ou fichiers de services Google.

## 📄 Licence

Ce projet est sous licence MIT. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---
*Développé avec ❤️ par Axel_rbe*
