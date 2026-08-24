insert into Story (id, title, plot)
VALUES ('5dba7832-7403-4e9b-b0e2-44f54f8154c0', 'O Feticeiro Da Montanha De Fogo', 'Somente um aventureiro imprudente partiria em uma busca tão perigosa sem primeiro descobrir o máximo possível a respeito da montanha e seus tesouros. Antes da sua chegada ao sopé da Montanha do Cume de Fogo, você passou diversos dias com as pessoas da cidadezinha local, a uns dois dias de viagem da base do monte. Por ser uma pessoa simpática, você não teve muita dificuldade em se relacionar com os camponeses da região. Embora eles contassem muitas histórias sobre o misterioso santuário do Feiticeiro, você não ficou muito convencido de que todas - ou alguma delas, na realidade - eram baseadas em fatos reais. Os moradores da vila tinham visto muitos aventureiros passarem por lá a caminho da montanha, mas muito poucos retornaram algum dia. A jornada que você tinha pela frente era extremamente perigosa, isso você sabia com certeza. Nenhum daqueles que retornaram à cidadezinha pensava em voltar à Montanha do Cume de Fogo. Parecia haver algum grau de verdade no boato de que o tesouro do Feiticeiro estava guardado em uma arca magnífica, com duas fechaduras, e que as chaves para estas fechaduras ficavam guardadas por vários seres horripilantes dentro das cavernas. O próprio Feiticeiro era um mágico de grande poder. Alguns o descreviam como sendo um velho, outros como um jovem. Alguns diziam que seu poder provinha de um baralho encantado, outros que era derivado das luvas de seda negra que ele sempre usava. A entrada da montanha era guardada por um bando de Goblins com o rosto cheio de verrugas, criaturas estúpidas que adoravam comer e beber. Nas câmaras mais interiores, os seres se tornavam mais assustadores. Para chegar às câmaras interiores você teria que atravessar um rio. O serviço de travessia era regular, mas o barqueiro gostava sempre de fazer bons negócios, por isso você deveria ter uma Peça de Ouro para a viagem. Os habitantes locais também o incentivaram a fazer um bom mapa de sua trajetória pois sem um mapa você terminaria se perdendo irremediavelmente no interior da montanha. Quando finalmente chegou o seu dia de partir, a vila inteira apareceu para desejar a você uma viagem segura. Os olhos de muitas da mulheres se encheram de lágrimas, tanto das jovens quanto das velhas. Você não conseguiu evitar de pensar se não seriam lágrimas antecipadas de sofrimento, choradas por olhos que não voltariam a vê-lo vivo.');

INSERT INTO paragraph(	paragraph_number, id, story_id, description, type)
VALUES (1, '1b176b3f-2400-4eac-ae64-ce6f0fcd8649','5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Finalmente a sua caminhada de dois dias chegou ao fim. Você desembainha a sua espada, coloca-a no chão e suspira aliviado, enquanto se abaixa para se sentar nas pedras cheias de musgo para um momento de descanso. Você se espreguiça, esfrega os olhos e, afinal, olha para a Montanha do Cume de Fogo. A própria montanha em si já tem um ar ameaçador. Algum animal gigantesco parece ter deixado as marcas de suas garras na encosta íngreme diante de você. Penhascos rochosos e pontudos se projetam, formando ângulos estranhos. No cume você já pode vislumbrar a sinistra coloração vermelha - provavelmente alguma vegetação misteriosa - que deu nome à montanha. Talvez ninguém jamais chegue a saber o que cresce lá em cima, uma vez que escalar o pico deve ser com certeza impossível. Sua busca está para começar. Do outro lado da clareira há uma escura entrada de caverna. Você pega a sua espada, levanta-se e considera que perigos podem estar à sua frente. Mas, com determinação, você recoloca a sua espada na bainha e se aproxima da caverna. Você dá uma primeira olhada na penumbra e vê paredes escuras e úmidas com poças de água no chão de pedra à sua frente. O ar é frio e úmido. Você acende a sua lanterna e avança cautelosamente pela escuridão. Teias de aranha tocam seu rosto e você ouve a movimentação de pés minúsculos: muito provavelmente, ratazanas. Você adentra a caverna. Depois de uns poucos metros, chega logo a uma encruzilhada.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (71, '9c750697-4567-423c-b2fd-3bd14524006d', '1b176b3f-2400-4eac-ae64-ce6f0fcd8649', 'Você vai virar para o oeste'),
       (278, 'c344ed25-0e9b-43b2-bad7-9c96bde25cb1', '1b176b3f-2400-4eac-ae64-ce6f0fcd8649', 'Você vai virar para o leste');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(	paragraph_number, id, story_id, description, type)
VALUES (2, '84a8aea8-3e8e-4067-9ce7-2ef360ed5f36','5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Teste a sua Sorte. Se você tiver sorte, escapa sem atrair a atenção do Ogro. Se você não tiver sorte, chuta acidentalmente uma pequena pedra que sai quicando pelo chão da caverna, o que faz você rogar uma praga.',
        'TEST');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (16, 'd9c6a7d6-50aa-46bd-8e1e-96db25f61824', '84a8aea8-3e8e-4067-9ce7-2ef360ed5f36', 'Você puxa a espada para o caso do Ogro ter ouvido o barulho'),
       (269, '4e9f0c8f-f000-4f18-896b-9268a4396318', '84a8aea8-3e8e-4067-9ce7-2ef360ed5f36', 'Se você tiver tido sorte, retorna silenciosamente pelo corredor até a encruzilhada.');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (3, '97a619a6-74ed-46cc-8784-12987c62a9b5','5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'O sino solta um som abafado e, passados alguns minutos, você vê um velho encarquilhado entrar em um pequeno bote a remo atracado na margem oposta. Ele rema lentamente até a sua margem, atraca o barco e vem mancando até você. Ele pede três Peças de Ouro. Quando você protesta por causa do preço, ele resmunga alguma desculpa esfarrapada sobre a “inflação.” Ele começa a ficar zangado com as suas reclamações.',
        'STORY');


INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (272, '7aa67b88-e24e-40e1-8ffb-964d8b39ce29', '97a619a6-74ed-46cc-8784-12987c62a9b5', 'Você paga as três peças de ouro'),
       (127, '4ad7dd18-79e2-44e1-8a71-19a968433413', '97a619a6-74ed-46cc-8784-12987c62a9b5', 'Você o ameaça');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (4, 'b48c0cc1-d489-4221-ba93-878710c029b0', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Você se encontra em um corredor que vai do norte para o sul. Para o norte, a passagem vira para leste alguns metros à frente. Para o sul, a passagem também vira para o leste.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (46, '19c82155-5b0f-48e1-8726-8077f56508d5', 'b48c0cc1-d489-4221-ba93-878710c029b0', 'Investigar a passagem ao norte'),
       (332, '842935db-6302-4dfd-8485-0e618637ab5f', 'b48c0cc1-d489-4221-ba93-878710c029b0', 'Ir para o sul');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (5, 'cbdc2cfb-d6a1-433e-a405-6232780e8593', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Há uma porta de madeira rústica na parede leste da passagem. Você coloca o ouvido colado na porta e percebe uma espécie de cantilena alegre em surdina.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (97, '2de1e6df-dd3d-4295-b19f-1f50a210f8a9', 'cbdc2cfb-d6a1-433e-a405-6232780e8593', 'Bater na porta e entrar'),
       (292, 'd709260f-f69b-4faa-ab0b-5612f467068e', 'cbdc2cfb-d6a1-433e-a405-6232780e8593', 'Continuar para o norte');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (6, '48b9e45c-8ebf-4316-8755-63c19c3504ab', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'A grande porta maciça não possui maçaneta. Você tenta arrombá-la, mas não adianta. A porta nem se mexe. Você resolve desistir e passar pela abertura no caminho leste-oeste, retornando um pouco.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (89, '27b8ce4a-37bd-402b-8426-b35b78063ec7', '48b9e45c-8ebf-4316-8755-63c19c3504ab', 'Passar pela abertura no caminho leste-oeste, retornando um pouco');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (7, '224166a8-3c19-45d7-b841-25f4dd5214df', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Você está na margem norte de um rio de correnteza rápida que corre em uma grande caverna subterrânea.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (214, '805803ff-0184-4264-a975-28f3e6fff04e', '224166a8-3c19-45d7-b841-25f4dd5214df', 'Continuar');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (8, '93cd9b7d-af21-4c90-bb36-3acd12a0725d', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'A passagem à sua frente termina em uma porta sólida. Você tenta escutar algo mas não ouve nada. Você experimenta a maçaneta, ela gira e você entra no aposento. Você olha em volta e, de repente, ouve um grito de guerra atrás de você: ao se virar, vê um homem selvagem que salta sobre você, brandindo uma grande arma. Trata-se de um BÁRBARO louco e você terá que lutar contra ele! BÁRBARO HABILIDADE 7 ENERGIA 6',
        'BATTLE');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (189, '8531500d-87b1-4f43-97c5-928bfd7c7098', '93cd9b7d-af21-4c90-bb36-3acd12a0725d', 'Fugir durante o confronto pela porta na parede norte'),
       (273, '45ec0133-0d62-49c5-b0f5-d080af7821d2', '93cd9b7d-af21-4c90-bb36-3acd12a0725d', 'Se você derrotar o Bárbaro');

