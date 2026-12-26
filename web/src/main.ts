import {toAttach} from "./models_selector/model_selector.js";
import {attach} from "./message_sending/submission.js";
import {openConnection} from "./server_util/sockets/sender.js";
import {loadMessages} from "./chat_handler/loader.js";
import {attachMenuButtons} from "./side_bar/actionMenu/return_button.js";


await openConnection();
attach();
await toAttach();
attachMenuButtons()
await loadMessages();