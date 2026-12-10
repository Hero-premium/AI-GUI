import {ServerStatus} from "./server_status.js";

let showedError = false;
export let serverIsReady = false;
await poll();


setInterval(async () => {
    await poll();
}, 5000);


function checkStatus() {
    if (!serverIsReady) {
        if (!showedError)
            alert("couldn't connect to the server, sure it's up?")
        showedError = true;
    } else {
        showedError = false;
    }
}

async function poll() {
    serverIsReady = await getServerStatus();
    checkStatus();
}


async function getServerStatus(): Promise<boolean> {
    try {
        const res = await fetch("http://localhost:8080/");
        if (!res.ok) {
            if (!showedError)
                console.error("failed to fetch " + res.statusText);
            return false;
        }
        const serverStatus = await res.json() as ServerStatus;
        if (!serverStatus.ready) console.error(serverStatus.message);
        return serverStatus.ready;
    } catch (e) {
        if (!showedError) console.error(e);
        return false;
    }
}