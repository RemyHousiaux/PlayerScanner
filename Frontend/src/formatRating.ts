// La note avec une virgule (7,5), ou un tiret si le service de notes ne répond pas
export function formatRating(rating: number | null): string {
    if (rating === null) {
        return "–";
    }
    return rating.toLocaleString("fr-BE");
}
