package com.underworld.screens;

import java.util.List;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.underworld.Main;
import com.underworld.data.RacesData;
import com.underworld.data.ClassesData;
import com.underworld.services.CharacterService;
import com.underworld.ui.UIStyle;

public class CriacaoPersonagemScreen implements Screen {

    private final Main game;
    private final int usuarioId;

    private Stage stage;
    private Skin skin;
    private Texture backgroundTex;
    private Image backgroundImg;

    private Label descricaoLabel;
    private Image previewImg;

    private String racaIdSelecionada = "humano";
    private String classeIdSelecionada = "warrior";
    private String generoSelecionado = "male";

    private Map<String, ImageButton> botoesRaca = new HashMap<>();
    private Map<String, ImageButton> botoesClasse = new HashMap<>();
    private Map<String, ImageButton> botoesGenero = new HashMap<>();

    private TextField nomeField;
    private CheckBox hardcoreCheck;

    private final List<String> racasDisponiveis = Arrays.asList(
        "anao_da_rocha", "centauro_da_penumbra", "demonio_abissal",
        "elfo_da_luz", "elfo_negro", "gnomo_luminar", "goblin_da_profundezas",
        "halfling", "humano", "morto_vivo", "orc_abissal", "troll_da_caverna"
    );

    private final List<String> classesDisponiveis = Arrays.asList("warrior", "mage", "archer");
    private final List<String> generosDisponiveis = Arrays.asList("male", "female");

    public CriacaoPersonagemScreen(Main game, int usuarioId) {
        this.game = game;
        this.usuarioId = usuarioId;
    }

    public static void exibir(Main game, int usuarioId) {
        game.setScreen(new CriacaoPersonagemScreen(game, usuarioId));
    }

    private int getRaceId(String id) {
        switch (id) {
            case "humano": return 9;
            case "elfo_negro": return 5;
            case "orc_abissal": return 11;
            case "goblin_da_profundezas": return 7;
            case "anao_da_rocha": return 1;
            case "elfo_da_luz": return 4;
            case "morto_vivo": return 10;
            case "gnomo_luminar": return 6;
            case "centauro_da_penumbra": return 2;
            case "troll_da_caverna": return 12;
            case "demonio_abissal": return 3;
            case "halfling": return 8;
            default: return 9;
        }
    }

    private int getClassId(String id) {
        switch (id) {
            case "warrior": return 1;
            case "mage": return 3;
            case "archer": return 2;
            default: return 1;
        }
    }

    // ✅ MÉTODO CORRIGIDO: Calcular atributos com dados REAIS da DB
    private Map<String, Integer> calcularAtributosPersonagem(String racaId, String classeId) {
        Map<String, Integer> atributos = new HashMap<>();
        
        // Atributos base
        int vidaBase = 100;
        int manaBase = 50;
        
        // ✅ BUSCAR DADOS REAIS DA DB
        int bonusVidaRaca = 0;
        int bonusManaRaca = 0;
        int bonusVidaClasse = 0;
        int bonusManaClasse = 0;
        
        try {
            // Buscar raça da DB
            Map<String, Object> racaResponse = CharacterService.getRacaById(getRaceId(racaId));
            if (racaResponse != null && Boolean.TRUE.equals(racaResponse.get("success"))) {
                Map<?, ?> racaData = (Map<?, ?>) racaResponse.get("data");
                if (racaData != null) {
                    // ✅ CORREÇÃO: Usar bônus diretamente (multiplicar por 5 em vez de 10)
                    bonusVidaRaca = racaData.containsKey("bonus_constituicao") ? 
                        ((Number) racaData.get("bonus_constituicao")).intValue() * 5 : 0;
                    bonusManaRaca = racaData.containsKey("bonus_inteligencia") ? 
                        ((Number) racaData.get("bonus_inteligencia")).intValue() * 5 : 0;
                    
                    System.out.println("[DB] Raça " + racaId + " - Bonus Vida: " + bonusVidaRaca + ", Bonus Mana: " + bonusManaRaca);
                }
            }
            
            // Buscar classe da DB
            Map<String, Object> classeResponse = CharacterService.getClasseById(getClassId(classeId));
            if (classeResponse != null && Boolean.TRUE.equals(classeResponse.get("success"))) {
                Map<?, ?> classeData = (Map<?, ?>) classeResponse.get("data");
                if (classeData != null) {
                    // ✅ CORREÇÃO: Usar bônus diretamente (multiplicar por 5 em vez de 10)
                    bonusVidaClasse = classeData.containsKey("bonus_constituicao") ? 
                        ((Number) classeData.get("bonus_constituicao")).intValue() * 5 : 0;
                    bonusManaClasse = classeData.containsKey("bonus_inteligencia") ? 
                        ((Number) classeData.get("bonus_inteligencia")).intValue() * 5 : 0;
                    
                    System.out.println("[DB] Classe " + classeId + " - Bonus Vida: " + bonusVidaClasse + ", Bonus Mana: " + bonusManaClasse);
                }
            }
        } catch (Exception e) {
            System.err.println("[ERRO] Falha ao buscar dados da DB: " + e.getMessage());
            // Fallback para valores hardcoded em caso de erro
            return calcularAtributosFallback(racaId, classeId);
        }
        
        // Calcular totais
        int vidaFinal = vidaBase + bonusVidaRaca + bonusVidaClasse;
        int manaFinal = manaBase + bonusManaRaca + bonusManaClasse;
        
        // Garantir valores mínimos
        vidaFinal = Math.max(vidaFinal, 50);
        manaFinal = Math.max(manaFinal, 20);
        
        atributos.put("vida", vidaFinal);
        atributos.put("vida_max", vidaFinal);
        atributos.put("mana", manaFinal);
        atributos.put("mana_max", manaFinal);
        
        // Debug dos cálculos
        System.out.println("=== 🎯 ATRIBUTOS CALCULADOS (DB) ===");
        System.out.println("Raça: " + racaId + " | Classe: " + classeId);
        System.out.println("Vida: " + vidaBase + " + " + bonusVidaRaca + " (raça) + " + bonusVidaClasse + " (classe) = " + vidaFinal);
        System.out.println("Mana: " + manaBase + " + " + bonusManaRaca + " (raça) + " + bonusManaClasse + " (classe) = " + manaFinal);
        System.out.println("=== FIM ATRIBUTOS ===");
        
        return atributos;
    }

    // ✅ MÉTODO FALLBACK: Usado se a DB não estiver disponível
    private Map<String, Integer> calcularAtributosFallback(String racaId, String classeId) {
        Map<String, Integer> atributos = new HashMap<>();
        
        int vidaBase = 100;
        int manaBase = 50;
        int bonusVidaRaca = 0;
        int bonusManaRaca = 0;
        int bonusVidaClasse = 0;
        int bonusManaClasse = 0;
        
        // Fallback para raças (valores hardcoded como backup)
        switch(racaId) {
            case "anao_da_rocha": bonusVidaRaca = 25; bonusManaRaca = -10; break;
            case "elfo_da_luz": bonusVidaRaca = -10; bonusManaRaca = 30; break;
            case "elfo_negro": bonusVidaRaca = -5; bonusManaRaca = 20; break;
            case "humano": bonusVidaRaca = 10; bonusManaRaca = 10; break;
            case "orc_abissal": bonusVidaRaca = 20; bonusManaRaca = -15; break;
            case "troll_da_caverna": bonusVidaRaca = 30; bonusManaRaca = -20; break;
            case "morto_vivo": bonusVidaRaca = 15; bonusManaRaca = 0; break;
            case "gnomo_luminar": bonusVidaRaca = -15; bonusManaRaca = 25; break;
            case "centauro_da_penumbra": bonusVidaRaca = 15; bonusManaRaca = 5; break;
            case "demonio_abissal": bonusVidaRaca = 10; bonusManaRaca = 15; break;
            case "goblin_da_profundezas": bonusVidaRaca = -5; bonusManaRaca = 5; break;
            case "halfling": bonusVidaRaca = 0; bonusManaRaca = 10; break;
        }
        
        // Fallback para classes
        switch(classeId) {
            case "warrior": bonusVidaClasse = 30; bonusManaClasse = -20; break;
            case "mage": bonusVidaClasse = -20; bonusManaClasse = 40; break;
            case "archer": bonusVidaClasse = 10; bonusManaClasse = 10; break;
        }
        
        int vidaFinal = vidaBase + bonusVidaRaca + bonusVidaClasse;
        int manaFinal = manaBase + bonusManaRaca + bonusManaClasse;
        
        vidaFinal = Math.max(vidaFinal, 50);
        manaFinal = Math.max(manaFinal, 20);
        
        atributos.put("vida", vidaFinal);
        atributos.put("vida_max", vidaFinal);
        atributos.put("mana", manaFinal);
        atributos.put("mana_max", manaFinal);
        
        System.out.println("=== ATRIBUTOS FALLBACK (Hardcoded) ===");
        System.out.println("Usando valores fallback para " + racaId + " " + classeId);
        return atributos;
    }

    // ✅ MÉTODO ATUALIZADO: Obter passivas com dados REAIS da DB
    private String obterPassivas(String racaId, String classeId) {
        StringBuilder passivas = new StringBuilder();
        
        try {
            // Buscar passiva da raça da DB
            Map<String, Object> racaResponse = CharacterService.getRacaById(getRaceId(racaId));
            if (racaResponse != null && Boolean.TRUE.equals(racaResponse.get("success"))) {
                Map<?, ?> racaData = (Map<?, ?>) racaResponse.get("data");
                if (racaData != null && racaData.containsKey("passiva")) {
                    String passivaRaca = (String) racaData.get("passiva");
                    if (passivaRaca != null && !passivaRaca.trim().isEmpty()) {
                        passivas.append(passivaRaca).append(";");
                        System.out.println("[DB] Passiva da raça: " + passivaRaca);
                    }
                }
            }
            
            // Buscar passiva da classe da DB (se existir no futuro)
            // Por enquanto usa fallback
            String passivaClasseFallback = obterPassivaClasseFallback(classeId);
            if (!passivaClasseFallback.isEmpty()) {
                passivas.append(passivaClasseFallback).append(";");
            }
            
        } catch (Exception e) {
            System.err.println("[ERRO] Falha ao buscar passivas da DB: " + e.getMessage());
            // Fallback para passivas hardcoded
            return obterPassivasFallback(racaId, classeId);
        }
        
        // Se não encontrou passivas na DB, usa fallback
        if (passivas.length() == 0) {
            return obterPassivasFallback(racaId, classeId);
        }
        
        return passivas.toString();
    }

    // ✅ FALLBACK para passivas
    private String obterPassivasFallback(String racaId, String classeId) {
        StringBuilder passivas = new StringBuilder();
        
        // Passivas por raça (fallback)
        switch(racaId) {
            case "humano": passivas.append("Versatilidade - +2 pontos extras para distribuir;"); break;
            case "anao_da_rocha": passivas.append("Pele de Pedra - Reduz 5% de dano físico recebido;"); break;
            case "elfo_da_luz": passivas.append("Benção Solar - Ganha +10% de cura recebida;"); break;
            case "elfo_negro": passivas.append("Sombras Ageis - 5% de chance de esquivar de ataques;"); break;
            case "orc_abissal": passivas.append("Raiva do Abismo - +10% de dano quando HP < 40%;"); break;
            case "troll_da_caverna": passivas.append("Regeneração Selvagem - Regenera 1% de HP a cada 3s fora de combate;"); break;
            case "morto_vivo": passivas.append("Imunidade à Dor - Não sofre penalidade de lentidão com HP baixo;"); break;
            case "gnomo_luminar": passivas.append("Truque Arcano - 5% de chance de reduzir custo de mana para 0;"); break;
            case "centauro_da_penumbra": passivas.append("Investida Selvagem - +10% de velocidade após atacar por 3s;"); break;
            case "demonio_abissal": passivas.append("Sede de Sangue - Cura 3% do dano físico causado;"); break;
            case "goblin_da_profundezas": passivas.append("Oportunista - +10% de dano em inimigos com menos de 30% de HP;"); break;
            case "halfling": passivas.append("Sortudo - 10% de chance de ignorar efeitos negativos;"); break;
        }
        
        // Passivas por classe (fallback)
        passivas.append(obterPassivaClasseFallback(classeId));
        
        return passivas.toString();
    }

    private String obterPassivaClasseFallback(String classeId) {
        switch(classeId) {
            case "warrior": return "Postura de Batalha - +10% de resistência a dano físico;";
            case "mage": return "Foco Arcano - +15% de dano mágico;";
            case "archer": return "Precisão Mortal - +10% de chance de acerto crítico;";
            default: return "";
        }
    }

    // ✅ MÉTODO NOVO: Debug detalhado da criação
    private void debugCriacaoPersonagem(String nome, String racaId, String classeId, String genero) {
        System.out.println("=== 🎯 DEBUG CRIAÇÃO PERSONAGEM ===");
        System.out.println("Nome: " + nome);
        System.out.println("Raça selecionada (string): " + racaId);
        System.out.println("Raça selecionada (ID): " + getRaceId(racaId));
        System.out.println("Classe selecionada (string): " + classeId);
        System.out.println("Classe selecionada (ID): " + getClassId(classeId));
        System.out.println("Gênero: " + genero);
        System.out.println("Usuário ID: " + usuarioId);
        
        // Debug do mapeamento completo
        System.out.println("--- MAPEAMENTO RAÇAS ---");
        for (String raca : racasDisponiveis) {
            System.out.println(raca + " -> ID: " + getRaceId(raca));
        }
        
        System.out.println("--- MAPEAMENTO CLASSES ---");
        for (String classe : classesDisponiveis) {
            System.out.println(classe + " -> ID: " + getClassId(classe));
        }
        System.out.println("=== FIM DEBUG ===");
    }

    // ✅ MÉTODO NOVO: Mapeia IDs para nomes corretos das classes de dados
    private String mapearNomeRacaParaData(String racaId) {
        if (racaId == null) return "Humano";
        
        switch(racaId.toLowerCase()) {
            case "humano": return "Humano";
            case "elfo_negro": return "Elfo Negro";
            case "orc_abissal": return "Orc Abissal";
            case "goblin_da_profundezas": return "Goblin da Profundeza";
            case "anao_da_rocha": return "Anão da Rocha";
            case "elfo_da_luz": return "Elfo da Luz";
            case "morto_vivo": return "Morto-Vivo";
            case "gnomo_luminar": return "Gnomo Luminar";
            case "centauro_da_penumbra": return "Centauro da Penumbra";
            case "troll_da_caverna": return "Troll da Caverna";
            case "demonio_abissal": return "Demônio Abissal";
            case "halfling": return "Halfling";
            default: return "Humano";
        }
    }

    // ✅ MÉTODO NOVO: Mapeia IDs para nomes corretos das classes
    private String mapearNomeClasseParaData(String classeId) {
        if (classeId == null) return "Guerreiro";
        
        switch(classeId.toLowerCase()) {
            case "warrior": return "Guerreiro";
            case "mage": return "Mago";
            case "archer": return "Arqueiro";
            default: return "Guerreiro";
        }
    }

    // ✅ CORRIGIDO: Criar ImageButton com estilo personalizado para borda
    private ImageButton criarBotaoComBorda(String caminhoIcone) {
        try {
            TextureRegionDrawable iconeNormal = new TextureRegionDrawable(
                new TextureRegion(new Texture(Gdx.files.internal(caminhoIcone)))
            );
            
            ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
            style.imageUp = iconeNormal;
            style.imageDown = iconeNormal;
            style.imageOver = iconeNormal;
            style.imageChecked = iconeNormal;
            
            if (skin != null) {
                style.up = skin.getDrawable("buttonUp");
                style.down = skin.getDrawable("buttonDown");
                style.over = skin.getDrawable("buttonOver");
                style.checked = skin.getDrawable("buttonChecked");
            }
            
            return new ImageButton(style);
        } catch (Exception e) {
            System.err.println("Erro ao carregar ícone: " + caminhoIcone + " - " + e.getMessage());
            return new ImageButton(skin);
        }
    }

    // ✅ MÉTODO NOVO: Descrições fallback
    private String getDescricaoRacaFallback(String raca) {
        switch(raca) {
            case "humano": return "Uma raça versátil e adaptável, conhecida por sua determinação e capacidade de sobreviver em qualquer ambiente.";
            case "elfo_negro": return "Elfos que se adaptaram às profundezas, desenvolvendo habilidades de furtividade e magias das sombras.";
            case "anao_da_rocha": return "Anões robustos que dominam a arte da mineração e forja nas cavernas mais profundas.";
            case "orc_abissal": return "Orcs fortalecidos pela energia abissal, temidos por sua força bruta e resistência.";
            case "elfo_da_luz": return "Elfos que mantiveram sua conexão com a luz mesmo nas profundezas, especialistas em magias curativas.";
            case "goblin_da_profundezas": return "Goblins astutos que prosperam no submundo, conhecidos por sua engenhosidade e trapaças.";
            case "morto_vivo": return "Seres que desafiaram a morte, imunes a muitas formas de dano convencional.";
            case "centauro_da_penumbra": return "Centauros ágeis que dominam os túneis e cavernas com sua velocidade incomparável.";
            case "demonio_abissal": return "Criaturas abissais com poderes demoníacos, temidas por todos no submundo.";
            case "troll_da_caverna": return "Trolls com incrível capacidade de regeneração, guardiões naturais das cavernas mais perigosas.";
            case "gnomo_luminar": return "Gnomos inventivos que usam tecnologia e magia para iluminar as trevas.";
            case "halfling": return "Pequenos e ágeis, mestres em sobreviver nas sombras sem serem notados.";
            default: return "Raça misteriosa das profundezas do UnderWorld.";
        }
    }

    // ✅ MÉTODO NOVO: Descrições fallback para classes
    private String getDescricaoClasseFallback(String classe) {
        switch(classe) {
            case "warrior": return "Especialista em combate corpo a corpo, utilizando armas pesadas e armaduras robustas. Excelente para iniciantes.";
            case "mage": return "Mestre das artes arcanas, capaz de conjurar poderosos feitiços elementais. Alta inteligência requerida.";
            case "archer": return "Atirador preciso que usa arcos e armas à distância para eliminar inimigos à longa distância. Alta destreza.";
            default: return "Classe especializada em técnicas únicas de combate.";
        }
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = UIStyle.skin();
        Gdx.input.setInputProcessor(stage);

        try {
            backgroundTex = new Texture(Gdx.files.internal("backgrounds/char_create_bg.jpg"));
        } catch (Exception e) {
            backgroundTex = new Texture(Gdx.files.internal("backgrounds/default_bg.jpg"));
        }
        backgroundImg = new Image(backgroundTex);
        backgroundImg.setFillParent(true);
        stage.addActor(backgroundImg);

        Table root = new Table();
        root.setFillParent(true);
        root.top().center();
        stage.addActor(root);

        Label titulo = new Label("Criação de Personagem", skin, "title");
        titulo.setAlignment(Align.center);
        root.add(titulo).center().padBottom(20).row();

        Table nomeTable = new Table();
        nomeTable.add(new Label("Nome:", skin)).padRight(10);
        nomeField = new TextField("", skin);
        nomeTable.add(nomeField).width(250);
        root.add(nomeTable).center().padBottom(20).row();

        root.add(new Label("Raças", skin, "subtitle")).padBottom(10).row();

        Table racasTable = new Table();
        for (String raca : racasDisponiveis) {
            ImageButton racaBtn = criarBotaoComBorda("icons/races/" + raca + ".png");
            
            botoesRaca.put(raca, racaBtn);
            
            racaBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    for (ImageButton btn : botoesRaca.values()) {
                        btn.setChecked(false);
                    }
                    racaBtn.setChecked(true);
                    racaIdSelecionada = raca;
                    atualizarDescricao();
                    atualizarPreview();
                }
            });
            racasTable.add(racaBtn).size(64).pad(5);
        }
        botoesRaca.get("humano").setChecked(true);
        root.add(racasTable).center().padBottom(20).row();

        Table mainRow = new Table();
        root.add(mainRow).expand().fill().row();

        Table classesCol = new Table();
        classesCol.add(new Label("Classes", skin, "subtitle")).padBottom(10).row();
        for (String classe : classesDisponiveis) {
            ImageButton classeBtn = criarBotaoComBorda("icons/classes/" + classe + ".png");
            
            botoesClasse.put(classe, classeBtn);
            
            classeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    for (ImageButton btn : botoesClasse.values()) {
                        btn.setChecked(false);
                    }
                    classeBtn.setChecked(true);
                    classeIdSelecionada = classe;
                    atualizarDescricao();
                    atualizarPreview();
                }
            });
            classesCol.add(classeBtn).size(64).pad(5).row();
        }
        botoesClasse.get("warrior").setChecked(true);
        mainRow.add(classesCol).top().padRight(20);

        Table cddCol = new Table();
        Table cddContainer = new Table(skin);
        cddContainer.setBackground(skin.getDrawable("window"));
        cddContainer.defaults().pad(15);

        descricaoLabel = new Label("", skin, "description");
        descricaoLabel.setWrap(true);
        descricaoLabel.setAlignment(Align.topLeft);
        cddContainer.add(descricaoLabel).width(450).height(250).top().left().row();

        cddCol.add(cddContainer).minHeight(320).row();

        Table hcGeneroRow = new Table();
        hcGeneroRow.defaults().pad(10);

        hardcoreCheck = new CheckBox("Modo Hardcore", skin);
        hcGeneroRow.add(hardcoreCheck).left().expandX();

        Table generoTable = new Table();
        for (String genero : generosDisponiveis) {
            ImageButton generoBtn = criarBotaoComBorda("icons/gender/" + genero + ".png");
            
            botoesGenero.put(genero, generoBtn);
            
            generoBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    for (ImageButton btn : botoesGenero.values()) {
                        btn.setChecked(false);
                    }
                    generoBtn.setChecked(true);
                    generoSelecionado = genero;
                    atualizarPreview();
                }
            });
            generoTable.add(generoBtn).size(64).pad(5);
        }
        botoesGenero.get("male").setChecked(true);
        hcGeneroRow.add(generoTable).right().expandX();
        cddCol.add(hcGeneroRow).padTop(10).row();
        mainRow.add(cddCol).padRight(20).top();

        Table previewBox = new Table();
        previewBox.defaults().pad(10);
        previewImg = new Image(new Texture(Gdx.files.internal("personagens/default.png")));
        previewBox.add(previewImg).size(220, 320);
        mainRow.add(previewBox).top().minHeight(320);

        atualizarDescricao();

        Table botoes = new Table();
        TextButton confirmar = new TextButton("Confirmar", skin, "confirmStyle");
        TextButton voltar = new TextButton("Voltar", skin, "backStyle");

        confirmar.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String nome = nomeField.getText();
                if (nome.isEmpty()) {
                    mostrarPopup("Digite um nome para o personagem!", Color.RED);
                    return;
                }

                debugCriacaoPersonagem(nome, racaIdSelecionada, classeIdSelecionada, generoSelecionado);

                // ✅ CALCULAR ATRIBUTOS COM BÔNUS (AGORA DA DB)
                Map<String, Integer> atributos = calcularAtributosPersonagem(racaIdSelecionada, classeIdSelecionada);
                
                // ✅ OBTER PASSIVAS (AGORA DA DB)
                String passivas = obterPassivas(racaIdSelecionada, classeIdSelecionada);

                Map<String, Object> characterData = new HashMap<>();
                characterData.put("nome", nome);
                characterData.put("raca_id", getRaceId(racaIdSelecionada));
                characterData.put("classe_id", getClassId(classeIdSelecionada));
                characterData.put("genero", generoSelecionado);
                characterData.put("nivel", 1);
                characterData.put("vida", atributos.get("vida"));
                characterData.put("vida_max", atributos.get("vida_max"));
                characterData.put("mana", atributos.get("mana"));
                characterData.put("mana_max", atributos.get("mana_max"));
                characterData.put("passivas", passivas);
                characterData.put("mapa", "Nexus de Nhar'Zul");

                String spritePath = "personagens/" + racaIdSelecionada + "/" + classeIdSelecionada + "_" + generoSelecionado + ".png";
                characterData.put("sprite_url", spritePath);

                Map<String, Object> response = CharacterService.saveCharacter(usuarioId, characterData);

                if (response != null && Boolean.TRUE.equals(response.get("success"))) {
                    mostrarPopup("Personagem criado com sucesso!", Color.GREEN);
                    EdicaoPersonagemScreen.exibir(game, "refresh", usuarioId);
                } else {
                    String msg = response != null ? (String) response.get("message") : "Erro desconhecido.";
                    mostrarPopup("Falha ao criar personagem: " + msg, Color.RED);
                }
            }
        });

        voltar.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                EdicaoPersonagemScreen.exibir(game, "refresh", usuarioId);
            }
        });

        botoes.add(confirmar).width(200).height(65).pad(15);
        botoes.add(voltar).width(200).height(65).pad(15);
        root.add(botoes).center().padTop(20).row();
    }

    private void atualizarDescricao() {
        String racaMapeada = mapearNomeRacaParaData(racaIdSelecionada);
        String classeMapeada = mapearNomeClasseParaData(classeIdSelecionada);
        
        System.out.println("=== DEBUG DETALHADO ===");
        System.out.println("Raça selecionada: " + racaIdSelecionada + " -> " + racaMapeada);
        System.out.println("Classe selecionada: " + classeIdSelecionada + " -> " + classeMapeada);
        
        String descricaoRaca = RacesData.getRaceDescription(racaMapeada);
        String descricaoClasse = ClassesData.getClassDescription(classeMapeada);
        
        System.out.println("RacesData.getRaceDescription('" + racaMapeada + "'): " + descricaoRaca);
        System.out.println("ClassesData.getClassDescription('" + classeMapeada + "'): " + descricaoClasse);
        
        if (descricaoRaca == null || descricaoRaca.isEmpty() || descricaoRaca.contains("não disponível")) {
            descricaoRaca = getDescricaoRacaFallback(racaIdSelecionada);
            System.out.println("Usando fallback para raça");
        }
        
        if (descricaoClasse == null || descricaoClasse.isEmpty() || descricaoClasse.contains("não disponível")) {
            descricaoClasse = getDescricaoClasseFallback(classeIdSelecionada);
            System.out.println("Usando fallback para classe");
        }
        
        // ✅ ADICIONAR INFO DE ATRIBUTOS NA DESCRIÇÃO (AGORA COM DADOS DA DB)
        Map<String, Integer> atributos = calcularAtributosPersonagem(racaIdSelecionada, classeIdSelecionada);
        String passivas = obterPassivas(racaIdSelecionada, classeIdSelecionada);
        
        String textoCompleto = "[RAÇA] " + racaIdSelecionada.toUpperCase() + "\n" + 
                              descricaoRaca + "\n\n" +
                              "[CLASSE] " + classeIdSelecionada.toUpperCase() + "\n" + 
                              descricaoClasse + "\n\n" +
                              "[ATRIBUTOS]\n" +
                              "HP: " + atributos.get("vida") + " | MP: " + atributos.get("mana") + "\n\n" +
                              "[PASSIVAS]\n" +
                              passivas.replace(";", "\n");
        
        descricaoLabel.setText(textoCompleto);
        
        System.out.println("Texto final definido na Label");
        System.out.println("=== FIM DEBUG ===");
    }

    private void atualizarPreview() {
        try {
            String path = "personagens/" + racaIdSelecionada + "/" +
                          classeIdSelecionada + "_" + generoSelecionado + ".png";
            previewImg.setDrawable(new TextureRegionDrawable(
                    new TextureRegion(new Texture(Gdx.files.internal(path))))
            );
        } catch (Exception e) {
            previewImg.setDrawable(new TextureRegionDrawable(
                    new TextureRegion(new Texture(Gdx.files.internal("personagens/default.png"))))
            );
        }
    }

    private void mostrarPopup(String msg, Color cor) {
        Label popup = new Label(msg, skin);
        popup.setColor(cor);
        popup.setFontScale(1.2f);
        popup.setAlignment(Align.center);
        popup.setPosition(
                (Gdx.graphics.getWidth() - popup.getPrefWidth()) / 2f,
                (Gdx.graphics.getHeight() / 2f) + 150
        );
        stage.addActor(popup);
        popup.getColor().a = 0f;
        popup.addAction(Actions.sequence(
                Actions.fadeIn(0.25f),
                Actions.delay(2.0f),
                Actions.fadeOut(0.5f),
                Actions.removeActor()
        ));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTex != null) backgroundTex.dispose();
    }
}