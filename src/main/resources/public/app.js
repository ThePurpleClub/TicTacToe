let gameId = null;

const statusEl = document.getElementById("status");
const boardEl = document.getElementById("board");
const computerControls = document.getElementById("computer-controls");

document.getElementById("setup").addEventListener("submit", (event) => {
    event.preventDefault();
    newGame();
});
document.getElementById("step").addEventListener("click", () => postAction("step"));
document.getElementById("auto").addEventListener("click", () => postAction("auto"));

async function newGame() {
    const size = Number(document.getElementById("size").value);
    const mode = Number(document.getElementById("mode").value);
    const response = await fetch("/api/games", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({size, mode})
    });
    const data = await response.json();
    if (!response.ok) {
        statusEl.textContent = data.error || "Could not start a game.";
        return;
    }
    render(data);
}

async function postAction(action, body) {
    if (!gameId) {
        return;
    }
    const response = await fetch("/api/games/" + gameId + "/" + action, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(body || {})
    });
    const data = await response.json();
    if (!response.ok) {
        statusEl.textContent = data.error || "That move did not work.";
        return;
    }
    render(data);
}

function render(state) {
    gameId = state.id;
    statusEl.textContent = state.message;
    computerControls.hidden = state.mode !== 3 || state.over;
    boardEl.style.gridTemplateColumns = "repeat(" + state.size + ", 1fr)";
    boardEl.replaceChildren();
    state.board.forEach((row, rowIndex) => {
        row.forEach((cell, colIndex) => {
            const button = document.createElement("button");
            button.type = "button";
            button.className = "cell";
            const mark = (cell || "").trim();
            button.textContent = mark;
            if (mark === "X" || mark === "O") {
                button.classList.add(mark.toLowerCase());
            }
            button.disabled = !state.acceptsHumanMove || mark !== "";
            button.addEventListener("click", () => postAction("moves", {row: rowIndex, col: colIndex}));
            boardEl.appendChild(button);
        });
    });
}

newGame();
