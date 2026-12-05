export function getModelsSelector() {
    const selector = document.getElementById("modelSelector") as HTMLSelectElement;
    if (selector != null) return selector;
    console.error("message form not found.");
    alert("bug :(");
    return null;
}