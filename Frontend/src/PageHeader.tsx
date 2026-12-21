import type { ReactNode } from "react";

type PageHeaderProps = {
    backLabel?: string;       // texte du lien de retour ; absent = pas de lien (page d'accueil)
    onBack?: () => void;
    accountMenu?: ReactNode;  // le bloc du compte, fourni par App ; absent sur les pages de connexion
};

// L'en-tête commun à toutes les pages.
// À gauche la navigation (le nom du site, le retour), à droite le compte : deux rôles, deux côtés.
function PageHeader({ backLabel, onBack, accountMenu }: PageHeaderProps) {
    return (
        <header className="page-header">
            <div className="header-nav">
                <span className="brand">PlayerScanner</span>
                {backLabel && onBack && (
                    <button type="button" className="button-back" onClick={onBack}>
                        <span aria-hidden="true">← </span>{backLabel}
                    </button>
                )}
            </div>
            {accountMenu && <div className="header-account">{accountMenu}</div>}
        </header>
    );
}

export default PageHeader;
