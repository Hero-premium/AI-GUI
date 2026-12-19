import {serverIsReady} from "../server_util/server_util.js";
import {getElement} from "../util/util.js";

export function getModelsSelector() {
    return getElement("modelSelector", HTMLSelectElement);
}

export async function getSelectedModel() {
    if (!await serverIsReady()) return;
    try {
        const res = await fetch("/model/current");
        if (!res.ok) return console.error("failed to fetch " + res.statusText);
        return await res.text();
    } catch (e) {
        console.error(e);
    }
}