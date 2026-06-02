# Guide Git : Workflow pour le Projet ERP Isicod

Ce guide est conçu pour aider les développeurs à adopter les bonnes pratiques de versionnement sur ce projet.

Notre branche principale d'intégration est **`dev`**.
L'objectif de ce workflow est de garder un historique toujours propre, d'avancer en parallèle sans se marcher sur les pieds, et d'éviter les "Merge Conflicts" gigantesques en fin de sprint.

---

## 💡 Les Règles d'Or
1. **Jamais de commit direct sur `dev`.**
2. Chaque nouvelle tâche ou correctif (issue, ticket) = **nouvelle branche**.
3. Faites des **commits réguliers et isolés**.
4. Effectuez un **rebase journalier** sur `dev` pour rester à jour avec le reste de l'équipe.

---

## 1️⃣ Préparer son environnement
Avant de commencer une nouvelle tâche, assurez-vous d'être sur la branche `dev` et d'avoir la version la plus récente depuis le serveur distant (origin).

```bash
git checkout dev
git pull origin dev
```

## 2️⃣ Créer sa branche de travail
Créez toujours votre branche de travail à partir de `dev`. Utilisez un nom de branche explicite (ex: `feature/code-de-la-tache/nom-de-la-tache`, `bugfix/correction-login`).

```bash
git checkout -b feature/code-de-la-tache/nom-de-ma-tache
```

## 3️⃣ Développer et Commiter
Codez votre fonctionnalité. Dès que vous avez un avancement logique qui fonctionne, créez un commit.

```bash
# Pour voir les fichiers modifiés
git status

# Pour ajouter vos modifications récentes
git add .

# Pour commiter avec un message clair
git commit -m "feat: ajout du formulaire de création de projet"
```

## 4️⃣ Le Rebase Journalier ⚠️ (TRÈS IMPORTANT)
Pour éviter que votre code ne s'éloigne trop du code des autres, vous devez synchroniser votre branche avec `dev` **tous les jours**, généralement le matin en arrivant ou après qu'un collègue ait fusionné une grosse fonctionnalité.

1. **Récupérez l'historique du serveur distant :**
   ```bash
   git fetch origin
   ```
2. **Rebasez (réappliquez) vos commits au-dessus du `dev` actuel :**
   ```bash
   git rebase origin/dev
   ```

### Que faire en cas de Conflits pendant le Rebase ?
Si Git met le rebase en pause parce que vous et un collègue avez modifié la même ligne :
1. Ouvrez votre IDE (IntelliJ, VS Code) : les fichiers en conflit seront mis en évidence.
2. Résolvez le conflit (choisissez le code qu'il faut garder).
3. Signalez à Git que le conflit est réglé avec :
   ```bash
   git add <fichiers-resolus>
   ```
4. Poursuivez le processus du rebase (ne faites PAS de `git commit` ici !) :
   ```bash
   git rebase --continue
   ```

## 5️⃣ Publier l'avancement (Sauvegarde Serveur)
Même si votre fonction n'est pas terminée, c'est une bonne pratique d'envoyer votre branche sur le serveur pour ne pas perdre votre travail localement.
```bash
git push -u origin feature/nom-de-ma-tache
```
*Note : Si vous avez fait un `rebase` après avoir déjà poussé votre branche, l'historique local aura changé. Git vous demandera de forcer la poussée :*
```bash
git push -f origin feature/nom-de-ma-tache
```

## 6️⃣ Finalisation et Fusion vers `dev`
Votre tâche est finie et testée localement.

1. Assurez-vous d'avoir fait un dernier rebase sur `origin/dev`.
2. Poussez votre branche sur le serveur (avec `push -f` si rebasée).
3. Connectez-vous à la plateforme (GitLab/GitHub/Bitbucket) de l'entreprise.
4. **Créez une Merge Request (ou Pull Request)** pointant depuis `feature/...` vers `dev`.
5. Une fois votre code validé lors de la revue par d'autres développeurs, il sera fusionné ("Merged") dans `dev`.