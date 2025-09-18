const rows = ["K", "J", "I", "H", "G", "F", "E", "D", "C", "B", "A"];
const container = document.getElementById("classic-seats");

// Get movie id from URL query
const urlParams = new URLSearchParams(window.location.search);
const movieId = urlParams.get("id");

// Render Classic seats dynamically
rows.forEach((r) => {
    const rowDiv = document.createElement("div");
    rowDiv.className = "row";
    rowDiv.innerHTML = `<div class="row-label">${r}</div>`;
    for (let i = 15; i >= 9; i--) {
        rowDiv.innerHTML += `<div class="seat" data-id="${r}${i}">${i}</div>`;
    }
    rowDiv.innerHTML += `<div class="gap"></div>`;
    for (let i = 8; i >= 1; i--) {
        rowDiv.innerHTML += `<div class="seat" data-id="${r}${i}">${i}</div>`;
    }
    container.appendChild(rowDiv);
    if (r === "G") {
        const gapDiv = document.createElement("div");
        gapDiv.className = "row-gap";
        container.appendChild(gapDiv);
    }
});

// Toggle seat select
document.addEventListener("click", (e) => {
    if (
        e.target.classList.contains("seat") &&
        !e.target.classList.contains("booked")
    ) {
        e.target.classList.toggle("selected");
    }
});

// Load seats from server
fetch(`/api/movies/${movieId}/seats`)
    .then((r) => r.json())
    .then((data) => {
        const { classic, recliner } = data;
        // mark booked classic seats
        rows.forEach((row, rowIdx) => {
            for (let col = 0; col < 15; col++) {
                if (classic[rowIdx][col]) {
                    const seatId = row + (15 - col);
                    const el = document.querySelector(
                        `.seat[data-id="${seatId}"]`
                    );
                    if (el) el.classList.add("booked");
                }
            }
        });
        // mark booked recliners
        recliner.forEach((val, idx) => {
            if (val) {
                const num = 13 - idx;
                const seatId = "L" + (num < 10 ? "0" + num : num);
                const el = document.querySelector(`.seat[data-id="${seatId}"]`);
                if (el) el.classList.add("booked");
            }
        });
    });

// Confirm button click
document
    .querySelector(".confirm-ticket button")
    .addEventListener("click", () => {
        const selected = Array.from(
            document.querySelectorAll(".seat.selected")
        ).map((el) => el.getAttribute("data-id"));
        const classicSel = selected.filter((s) => s[0] !== "L");
        const reclinerSel = selected.filter((s) => s[0] === "L");

        fetch(`/api/movies/${movieId}/book`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                classic: classicSel,
                recliner: reclinerSel,
            }),
        })
            .then((r) => r.json())
            .then((data) => {
                // refresh booked status
                document.querySelectorAll(".seat.selected").forEach((el) => {
                    el.classList.remove("selected");
                    el.classList.add("booked");
                });
            });
    });
