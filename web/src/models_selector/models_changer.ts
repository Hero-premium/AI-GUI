import {getModelsSelector} from "./util.js";
import {showServerDown} from "../util.js";

export function attachListener() {
    const selector = getModelsSelector()
    if (selector == null) return;
    selector.addEventListener("change", onPress);
}

async function onPress() {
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
        showServerDown(e);
    }
}