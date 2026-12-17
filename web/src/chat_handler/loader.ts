import {serverIsReady} from "../server_util/server_util.js";
import {sendMessage} from "../server_util/sockets/sender.js";
import {RequestType} from "../server_util/sockets/request_type.js";

export async function loadMessages() {
    if (!await serverIsReady()) return;
    await sendMessage({
        requestType: RequestType.LOAD_MESSAGES,
        content: null
    });
}