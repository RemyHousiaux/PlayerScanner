type HomePageProps = {
    onOpenMatch: () => void;
    onCreateMatch: ()=> void;
};

function HomePage({ onOpenMatch, onCreateMatch }: HomePageProps) {
    return (
        <main>
            <h1>Player Scanner</h1>
            <button onClick={onOpenMatch}>Open match</button>
            <button onClick={onCreateMatch}>Create a match</button>
        </main>
    );
}

export default HomePage;