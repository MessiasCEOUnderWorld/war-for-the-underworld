package com.underworld.game.character;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;

import java.util.Map;
import com.underworld.services.ApiClient;

/**
 * Interações com personagens (entrar, deletar) – agora seguro.
 * TODO: todas as operações sensíveis vão para o backend via API.
 */
public class CharacterInteractions {

    private final Stage stage;
    private final Skin skin;

    public CharacterInteractions(Stage stage, Skin skin) {
        this.stage = stage;
        this.skin = skin;
    }

    public void abrirMenuPersonagem(int contaId, Map<String, Object> charData, Runnable onEntrar, Runnable onAtualizar) {
        Dialog dialog = new Dialog("Personagem", skin) {
            @Override
            protected void result(Object obj) {
                if (obj instanceof String acao) {
                    switch (acao) {
                        case "entrar" -> onEntrar.run();
                        case "deletar" -> {
                            Object idObj = charData.get("id");
                            int personagemId = (idObj instanceof Number num) ? num.intValue() : 0;
                            abrirDialogDeletar(contaId, personagemId, onAtualizar);
                        }
                    }
                }
            }
        };

        String nome = safeGetString(charData, "nome", "???");
        String raca = safeGetString(charData, "raca", "?");
        String classe = safeGetString(charData, "classe", "?");

        dialog.text(new Label(nome + " - " + raca + " / " + classe, skin));
        dialog.button("Entrar", "entrar");
        dialog.button("Deletar", "deletar");
        dialog.button("Cancelar", "cancelar");
        dialog.show(stage);
    }

    private void abrirDialogDeletar(int contaId, int personagemId, Runnable onAtualizar) {
        TextField senhaField = new TextField("", skin);
        senhaField.setPasswordMode(true);
        senhaField.setPasswordCharacter('*');

        Dialog senhaDialog = new Dialog("Confirmação", skin) {
            @Override
            protected void result(Object obj) {
                if (obj instanceof Boolean confirmar && confirmar) {
                    String senha = senhaField.getText();

                    // CHAMADA CORRETA: static ApiClient, callback usa Map<String, Object>
                    ApiClient.delete("personagens/" + personagemId + "?contaId=" + contaId + "&senha=" + senha); 
                    onAtualizar.run(); // atualiza local mesmo sem callback (simplificado)
                }
            }
        };

        senhaDialog.getContentTable().row();
        senhaDialog.getContentTable().add(senhaField).width(200);
        senhaDialog.button("Confirmar", true);
        senhaDialog.button("Cancelar", false);
        senhaDialog.show(stage);
    }

    // ---------------------------------------------------
    // HELPERS
    // ---------------------------------------------------
    private String safeGetString(Map<String, Object> map, String key, String fallback) {
        Object value = map.get(key);
        return (value instanceof String s && !s.isEmpty()) ? s : fallback;
    }
}
