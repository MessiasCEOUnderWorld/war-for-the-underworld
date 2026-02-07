package com.underworld.game.ui.overlay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.underworld.game.network.WebSocketManager;
import com.underworld.game.ui.ChatWindow;

import java.lang.reflect.Method;

/**
 * ChatOverlay
 * Responsável SOMENTE pelo chat:
 * - cria Skin + ChatWindow
 * - adiciona no Stage
 * - abre/fecha e controla foco de teclado
 *
 * Não depende do MapScreen.
 */
public class ChatOverlay {

    private final Stage stage;
    private final WebSocketManager ws;

    private Skin skin;
    private ChatWindow chat;

    public ChatOverlay(Stage stage, WebSocketManager ws) {
        this.stage = stage;
        this.ws = ws;
    }

    /** Cria e registra o chat no stage (chame 1x no show()). */
    public void init() {
        if (skin == null) {
            skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        }

        if (chat == null) {
            chat = new ChatWindow("Chat", skin, ws);
            chat.setPosition(50, 50);
            chat.setSize(450, 350);

            // Adiciona APENAS UMA vez
            stage.addActor(chat);

            // começa fechado
            setOpen(false);
        }
    }

    public ChatWindow getChatWindow() {
        return chat;
    }

    public boolean isOpen() {
        if (chat == null) return false;

        // prefer API nova (isOpen)
        try {
            Method m = chat.getClass().getMethod("isOpen");
            Object r = m.invoke(chat);
            return (r instanceof Boolean) && (Boolean) r;
        } catch (Throwable ignored) {}

        // fallback: Scene2D visibility
        return chat.isVisible();
    }

    public void toggle() {
        setOpen(!isOpen());
    }

    public void setOpen(boolean open) {
        if (chat == null) return;

        // prefer API nova (setOpen)
        boolean ok = false;
        try {
            Method m = chat.getClass().getMethod("setOpen", boolean.class);
            m.invoke(chat, open);
            ok = true;
        } catch (Throwable ignored) {}

        if (!ok) {
            // fallback: visibilidade/touchable
            chat.setVisible(open);
            chat.setTouchable(open ? Touchable.enabled : Touchable.disabled);
        }

        // foco de teclado
        if (open) {
            try {
                Method focus = chat.getClass().getMethod("focus", Stage.class);
                focus.invoke(chat, stage);
            } catch (Throwable ignored) {
                stage.setKeyboardFocus(chat);
            }
        } else {
            stage.setKeyboardFocus(null);
        }
    }

    /** Se true, o gameplay deve ignorar input (chat está ativo). */
    public boolean isBlockingGameplayInput() {
        return isOpen();
    }

    public void resize(int w, int h) {
        // Opcional: reposicionar se você quiser
    }

    public void dispose() {
        // Importante: NÃO dispose o Stage aqui (o dono é o MapScreen)
        if (skin != null) skin.dispose();
        skin = null;
        chat = null;
    }
}
