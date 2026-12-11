import {serverIsReady} from "../server_util/server_util.js";

export function getModelsSelector() {
    const selector = document.getElementById("modelSelector") as HTMLSelectElement;
    if (selector != null) return selector;
    console.error("message form not found.");
    alert("bug :(");
    return null;
}

export async function getSelectedModel() {
    if (!await serverIsReady()) return;
    try {
        const res = await fetch("http://localhost:8080/currentModel");
        if (!res.ok) return console.error("failed to fetch " + res.statusText);
        return await res.text();
    } catch (e) {
        console.error(e);
    }
}