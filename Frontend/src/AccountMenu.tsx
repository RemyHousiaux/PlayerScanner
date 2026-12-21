import { useState } from "react";
import { logout } from "./api";
import type { CurrentUser } from "./types";

type AccountMenuProps = {
    user: CurrentUser | null;
    onLoginClick: () => void;
    onLoggedOut: () => void;
};

// À droite de l'en-tête : « Connexion coach », ou un seul bloc avec le coach et « Se déconnecter »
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
            <div className="account">
                {/* aria-hidden : l'initiale est décorative, le nom complet est lu juste après */}
                <span className="account-avatar" aria-hidden="true">{user.username.charAt(0).toUpperCase()}</span>
                <span className="account-name" title={user.username}>{user.username}</span>
                <button type="button" className="account-logout" onClick={() => void handleLogout()}>Se déconnecter</button>
            </div>
        </>
    );
}

export default AccountMenu;
