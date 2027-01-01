import { useEffect, useState } from "react";
import { searchClubs } from "./api";
import type { ClubSummary } from "./types";

// Cherche les clubs pendant la saisie. Utilisé par l'accueil et par la création de match.
export function useClubSearch(searchText: string) {
    // Les clubs trouvés, avec le texte qui a servi à les chercher. null = pas encore cherché
    const [results, setResults] = useState<{ text: string; clubs: ClubSummary[] } | null>(null);
    const [failedText, setFailedText] = useState<string | null>(null); // le texte dont la recherche a échoué

    const text = searchText.trim();
    const canSearch = text.length >= 2; // une seule lettre donnerait trop de clubs
    const upToDate = results?.text === text; // faux si on a retapé quelque chose depuis
    const failed = canSearch && !upToDate && failedText === text;
    const searching = canSearch && !upToDate && !failed;

    // On attend 300 millisecondes sans nouvelle lettre avant d'appeler le backend
    useEffect(() => {
        if (!canSearch) return;

        let outdated = false; // vrai si le texte a changé pendant qu'on attendait la réponse
        const timer = setTimeout(() => {
            searchClubs(text)
                .then((clubs) => {
                    if (outdated) return;
                    setResults({ text, clubs });
                    setFailedText(null);
                })
                .catch(() => {
                    if (!outdated) setFailedText(text);
                });
        }, 300);

        return () => {
            outdated = true;
            clearTimeout(timer);
        };
    }, [text, canSearch]);

    return { results: canSearch && upToDate ? results : null, searching, failed };
}
