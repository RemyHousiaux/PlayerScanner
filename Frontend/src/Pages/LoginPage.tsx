import { useState, type SubmitEvent } from "react";
import { login } from "../api";
import type { CurrentUser } from "../types";
import "./Pages.css";

type LoginPageProps = {
    onCancel: () => void;
    onLoggedIn: (user: CurrentUser) => void;
};

function LoginPage({ onCancel, onLoggedIn }: LoginPageProps) {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault(); // empêche le navigateur de recharger la page
        setError("");
        setLoading(true);

        try {
            const user = await login(username.trim(), password);
            if (user === null) {
                setError("Nom d'utilisateur ou mot de passe incorrect.");
                setPassword("");
                return;
            }
            onLoggedIn(user);
        } catch {
            setError("La connexion n'a pas pu aboutir. Réessaie dans un instant.");
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="page">
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <button type="button" className="button-quiet" onClick={onCancel}>Retour</button>
            </header>

            <main className="login">
                <h1 className="page-title">Connexion coach</h1>

                <form className="match-form" onSubmit={handleSubmit}>
                    <label>
                        Nom d'utilisateur
                        <input
                            required
                            autoComplete="username"
                            autoCapitalize="none"
                            value={username}
                            onChange={(event) => setUsername(event.target.value)}
                        />
                    </label>
                    <label>
                        Mot de passe
                        <input
                            type="password"
                            required
                            autoComplete="current-password"
                            value={password}
                            onChange={(event) => setPassword(event.target.value)}
                        />
                    </label>
                    <button type="submit" disabled={loading}>
                        {loading ? "Connexion…" : "Se connecter"}
                    </button>
                    {error && <p className="message-error" role="alert">{error}</p>}
                </form>
            </main>
        </div>
    );
}

export default LoginPage;
