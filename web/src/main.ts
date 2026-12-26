import {toAttach} from "./models_selector/model_selector.js";
import {attach} from "./message_sending/submission.js";
import {openConnection} from "./server_util/sockets/sender.js";
import {loadMessages} from "./chat_handler/loader.js";
import {attachMenuButtons} from "./side_bar/actionMenu/return_button.js";
import {attachMainButtons} from "./side_bar/action_buttons/buttons_logic.js";
import {attachConversationsLoader} from "./side_bar/conversations/conversations_loader.js";


await openConnection();
attach();
await toAttach();
await attachConversationsLoader();
attachMenuButtons()
attachMainButtons();
await loadMessages();