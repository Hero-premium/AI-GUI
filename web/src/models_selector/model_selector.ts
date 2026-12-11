import {getModelsSelector} from "./util.js";
import {attachListener} from "./models_changer.js";
import {serverIsReady} from "../server_util/server_util.js";

function showNoModels(select: HTMLSelectElement) {
    select.replaceChildren(new Option("No models found", ""));
}

export async function toAttach() {
    await loadModels();
    await attachListener()
}

async function loadModels() {
    const selector = getModelsSelector();
    if (selector == null) return;
    const models = await getModelsFromServer();
    if (models == null) return showNoModels(selector);
    const options = Object.values(models).map(m => {
        const name = m.localAi.modelName;
        const option = new Option(name, name);
        option.disabled = !m.isAvailable;
        return option;
    });

    if (options.length === 0) {
        showNoModels(selector);
        return;
    }
    selector.replaceChildren(...options);
}

async function getModelsFromServer(): Promise<Model | null> {
    if (!await serverIsReady()) return null;
    try {
        const res = await fetch("http://localhost:8080/models");
        if (!res.ok) {
            console.error("failed to fetch " + res.statusText);
            return null;
        }
        return await res.json();
    } catch (e) {
        console.error(e);
        return null;
    }
}