import {getModelsSelector, getSelectedModel} from "./util.js";
import {serverIsReady} from "../server_util/server_util.js";

export async function attachListener() {
    const selector = getModelsSelector()
    if (selector == null) return;
    selector.addEventListener("change", onPress);
    const currentModel = await getSelectedModel();
    if (currentModel == null || currentModel == "") return;
    selector.value = currentModel;
}

async function onPress() {
    if (!await serverIsReady()) return;
    const selector = getModelsSelector()
    if (selector == null) return;
    try {
        const res = await fetch("http://localhost:8080/setModel", {
            method: "POST",
            headers: {"Content-Type": "text/plain"},
            body: selector.value,
        });
        if (!res.ok) console.error("something went wrong " + res.statusText);
    } catch (e) {
        console.error(e);
    }
}