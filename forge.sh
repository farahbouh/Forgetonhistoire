#!/bin/bash
# Lanceur pour Forge ton histoire
cd "$(dirname "$0")/api" || exit 1

afficher_menu() {
    echo ""
    echo "=== Forge ton histoire — Lanceur ==="
    echo "1. Lancer l'API REST (port 8080)"
    echo "2. Lancer la console interactive"
    echo "3. Lancer les tests (JUnit)"
    echo "4. Voir le rapport HTML des tests"
    echo "5. Build complet (compile + tests)"
    echo "0. Quitter"
}

while true; do
    afficher_menu
    read -p "Votre choix : " choix
    case "$choix" in
        1) echo ">>> API sur http://localhost:8080 (Ctrl+C pour revenir)"; ./gradlew bootRun ;;
        2) echo ">>> Console interactive (0 ou Ctrl+C pour quitter)"; ./gradlew bootRun --args='--forge.console=true --spring.main.web-application-type=none' --console=plain ;;
        3) ./gradlew test && echo "Tests OK — rapport : build/reports/tests/test/index.html" ;;
        4) [ -f build/reports/tests/test/index.html ] && xdg-open build/reports/tests/test/index.html || echo "Pas de rapport, lance d'abord les tests (option 3)" ;;
        5) ./gradlew build ;;
        0) echo "A bientot !"; exit 0 ;;
        *) echo "Choix inconnu." ;;
    esac
done
