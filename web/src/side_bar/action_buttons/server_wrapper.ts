import {serverIsReady} from "../../server_util/server_util.js";

export async function newConversation() {
    if (!await serverIsReady()) return;
    try {
        const res = await fetch("/conversation/new", {
            method: "POST",
        });
        if (!res.ok) return console.error("failed to fetch " + res.statusText);
        return await res.json();
    } catch (e) {
        console.error(e);
    }
}