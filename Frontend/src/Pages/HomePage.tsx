type HomePageProps = {
    onOpenMatch: () => void;
};

function HomePage({ onOpenMatch }: HomePageProps) {
    return (
        <main>
            <h1>Player Scanner</h1>
            <button onClick={onOpenMatch}>Open match</button>
        </main>
    );
}

export default HomePage;