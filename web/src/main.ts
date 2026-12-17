import {toAttach} from "./models_selector/model_selector.js";
import {attach} from "./message_sending/submission.js";
import {openConnection} from "./server_util/sockets/sender.js";


async function attachListeners() {
    attach();
    await toAttach();
}

await openConnection()
await attachListeners();
