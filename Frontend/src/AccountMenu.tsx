import { useState } from "react";
import { logout } from "./api";
import type { CurrentUser } from "./types";

type AccountMenuProps = {
    user: CurrentUser | null;
    onLoginClick: () => void;
    onLoggedOut: () => void;
};

// Dans l'en-tête de chaque page : « Connexion coach », ou le nom du coach et « Se déconnecter »
function AccountMenu({ user, onLoginClick, onLoggedOut }: AccountMenuProps) {
    const [error, setError] = useState("");

    async function handleLogout() {
        setError("");
        try {
            await logout();
            onLoggedOut();
        } catch {
            setError("La déconnexion a échoué. Réessaie.");
        }
    }

    if (user === null) {
        return <button type="button" className="button-quiet" onClick={onLoginClick}>Connexion coach</button>;
    }

    return (
        <>
            {error && <span className="account-error" role="alert">{error}</span>}
            <span>{user.username}</span>
            <button type="button" className="button-quiet" onClick={() => void handleLogout()}>Se déconnecter</button>
        </>
    );
}

export default AccountMenu;
