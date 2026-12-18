import { useState, type SubmitEvent } from "react";
import { login, register } from "../api";
import type { CurrentUser } from "../types";
import { findFormError } from "../formValidation";
import "./Pages.css";

type RegisterPageProps = {
    onCancel: () => void;
    onLoginClick: () => void;
    onRegistered: (user: CurrentUser) => void;
};

function RegisterPage({ onCancel, onLoginClick, onRegistered }: RegisterPageProps) {
    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault(); // empêche le navigateur de recharger la page
        const formError = findFormError(event.currentTarget);
        if (formError !== null) {
            setError(formError);
            return;
        }
        setError("");
        setLoading(true);
        let accountCreated = false;

        try {
            const refusal = await register({ username: username.trim(), email: email.trim(), password });
            if (refusal !== null) {
                setError(refusal);
                return;
            }
            accountCreated = true;

            // Le compte existe : on connecte tout de suite le coach, sans lui redemander son mot de passe
            const user = await login(email.trim(), password);
            if (user === null) {
                throw new Error("Connexion refusée après l'inscription");
            }
            onRegistered(user);
        } catch {
            setError(accountCreated
                ? "Ton compte est créé, mais la connexion a échoué. Essaie de te connecter."
                : "Le compte n'a pas pu être créé. Réessaie dans un instant.");
        } finally {
            setLoading(false);
        }
    }

    // Les contraintes (maxLength, minLength…) sont les mêmes que dans le record Java RegisterRequest.
    // Ici elles aident l'utilisateur ; celles du backend protègent les données.
    return (
        <div className="page">
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <button type="button" className="button-quiet" onClick={onCancel}>Retour</button>
            </header>

            <main className="login">
                <h1 className="page-title">Inscription coach</h1>

                <form className="match-form" noValidate onSubmit={handleSubmit}>
                    <label>
                        Nom
                        <input
                            required
                            maxLength={50}
                            autoComplete="name"
                            aria-describedby="username-hint"
                            value={username}
                            onChange={(event) => setUsername(event.target.value)}
                        />
                    </label>
                    <p id="username-hint" className="form-hint">C'est le nom affiché sur le site.</p>
                    <label>
                        Email
                        <input
                            type="email"
                            required
                            maxLength={100}
                            autoComplete="username"
                            aria-describedby="email-hint"
                            value={email}
                            onChange={(event) => setEmail(event.target.value)}
                        />
                    </label>
                    <p id="email-hint" className="form-hint">Il te servira à te connecter.</p>
                    <label>
                        Mot de passe
                        <input
                            type="password"
                            required
                            minLength={8}
                            maxLength={72}
                            autoComplete="new-password"
                            aria-describedby="password-hint"
                            value={password}
                            onChange={(event) => setPassword(event.target.value)}
                        />
                    </label>
                    <p id="password-hint" className="form-hint">Au moins 8 caractères.</p>
                    <button type="submit" disabled={loading}>
                        {loading ? "Création…" : "Créer mon compte"}
                    </button>
                    {error && <p className="message-error" role="alert">{error}</p>}
                </form>

                <p className="login-switch">
                    Déjà un compte ?{" "}
                    <button type="button" className="button-quiet" onClick={onLoginClick}>Se connecter</button>
                </p>
            </main>
        </div>
    );
}

export default RegisterPage;
