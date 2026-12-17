import {toAttach} from "./models_selector/model_selector.js";
import {attach} from "./message_sending/submission.js";
import {loadMessages} from "./chat_handler/loader.js";
import {openConnection} from "./server_util/sockets/sender.js";

        socket.onmessage = (event) => {
            displayMessage(JSON.parse(event.data) as Message);
        };

        socket.onclose = () => {
            console.log("Disconnected");
        };

        socket.onerror = (error) => {
            console.error("WebSocket error:", error);
        };
        sendMessage(toSend)

        function sendMessage(message: string) {
            if (socket.readyState === WebSocket.OPEN) {
                socket.send(message);
            } else if (socket.readyState === WebSocket.CONNECTING) {
                messageQueue.push(message);
            } else {
                console.error("WebSocket is closed. Cannot send.");
            }
        }
    } catch (e) {
        console.error(e);
    }
}

function drainQueue(messageQueue: string[], socket: WebSocket) {
    while (messageQueue.length > 0) {
        const data = messageQueue.shift();
        if (data == undefined) return;
        socket.send(data);
    }
}

async function attachListeners() {
    attach();
    await toAttach();
}

await openConnection()
await attachListeners();
