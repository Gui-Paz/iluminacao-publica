document.addEventListener("DOMContentLoaded", () => {
  document.querySelectorAll(".table").forEach((table) => {
    const labels = Array.from(table.querySelectorAll("thead th")).map((cell) =>
      cell.textContent.trim()
    );

    if (labels.length === 0) {
      return;
    }

    table.classList.add("mobile-card-table");
    table.querySelectorAll("tbody tr").forEach((row) => {
      Array.from(row.children).forEach((cell, index) => {
        if (!cell.dataset.label && labels[index]) {
          cell.dataset.label = labels[index];
        }
      });
    });
  });
});
