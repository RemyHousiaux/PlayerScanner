// Vérifie les règles écrites dans le HTML (required, type="email", minLength…) avant l'envoi.
// Le navigateur sait le faire seul, mais il affiche une petite bulle qui disparaît vite :
// on met donc le formulaire en noValidate et on affiche nous-mêmes un message qui reste visible.
// Renvoie le message à afficher, ou null si tout est correct.
export function findFormError(form: HTMLFormElement): string | null {
    // :invalid = les champs qui ne respectent pas leurs règles, dans l'ordre de la page
    const invalidField = form.querySelector<HTMLInputElement | HTMLSelectElement>(":invalid");
    if (invalidField === null) return null;

    invalidField.focus(); // place le curseur sur le champ à corriger
    // labels = les <label> du champ, qu'ils l'entourent ou qu'ils le désignent avec htmlFor.
    // firstChild = le texte du label, sans le texte des éléments qu'il contient
    const label = invalidField.labels?.[0]?.firstChild?.textContent?.trim();
    // validationMessage est écrit par le navigateur, dans la langue de l'utilisateur
    return label ? `${label} : ${invalidField.validationMessage}` : invalidField.validationMessage;
}
