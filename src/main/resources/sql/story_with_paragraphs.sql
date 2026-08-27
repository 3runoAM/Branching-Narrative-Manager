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


------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (9, '89847358-73f2-43e6-92b2-a22f90848018', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Surpreso com o sucesso de seu próprio blefe, você resolve apelar um pouco mais para a sua sorte. Você pode examinar as ferramentas dos Esqueletos ou fingir que está procurando por papéis de trabalho e vasculharas gavetas dos vários bancos.',  'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (34, 'fdd1dc3c-3ec1-4659-baa6-ae64adef564f', '89847358-73f2-43e6-92b2-a22f90848018', 'Examinar as ferramentas dos esqueletos'),
       (322, '78ea0715-36ea-48c8-a1f1-c106bb3c6cc2', '89847358-73f2-43e6-92b2-a22f90848018', 'Vasculhar as gavetas');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (10, '93e0fdbf-e59e-47c6-8a81-c0873b160641', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Você chega de volta à encruzilhada e toma o caminho do norte',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (77, 'f18ce082-e957-453d-b0ad-919fea6f79b9', '93e0fdbf-e59e-47c6-8a81-c0873b160641', 'Vá para 77');


------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (11, 'eb29f265-7a9b-4b05-8908-5a920f56df93', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Você segue a passagem na direção oeste até que ela vira, contornando uma curva, para o sul. Pouco antes da curva há um aviso que diz “Em Construção”. À sua frente começa uma escada que desce. Somente três degraus foram construídos até agora. Diversas pás, picaretas e outras ferramentas estavam espalhadas pelo chão junto aos degraus mas, quando você virou a curva, elas subitamente entraram em atividade sozinhas e começaram a trabalhar nos degraus. Você está agora assistindo às várias ferramentas cavando e martelando, como se fossem manuseadas por trabalhadores invisíveis. Uma cantoria em surdina vai se tornando cada vez mais alta e você identifica as palavras: “Rá-rá, Rá-rá, Lá vamos nós trabalhar...” Enquanto você fica assistindo, começa a rir - a cena é bem divertida. Você senta e fica assistindo, conseguindo até mesmo bater um papo com algumas das ferramentas mágicas. Ganhe 2 pontos de ENERGIA e 1 ponto de HABILIDADE enquanto relaxa. Depois retorne pela passagem até a encruzilhada, por onde você pode ir para o norte ou para o sul',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (366, '4e9496b0-3538-44e4-9559-2988e45a944f', 'eb29f265-7a9b-4b05-8908-5a920f56df93', 'Para o norte'),
       (250, '51333ca4-9faf-4844-843e-f6aec8ae74d0', 'eb29f265-7a9b-4b05-8908-5a920f56df93', 'Para o sul');


------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (12, '53ff6d95-9163-499b-86a9-06d82061d6f5', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Quando você puxa a alavanca, um barulho ensurdecedor de campainha ecoa pelas passagens. Você desesperadamente empurra a alavanca de volta para parar o alarme, mas ela já teve o seu efeito. Você ouve passos que se aproximam pelo corredor. Vá para 161 para descobrir o que você atraiu. Anote o número 12 para que você possa retornar a esta etapa depois de lutar em sua batalha',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (161, 'a7882f7a-da00-4913-842c-deedb093a6f3', '53ff6d95-9163-499b-86a9-06d82061d6f5', 'Vá para 161 para descobrir o que você atraiu'),
       (256, '2138873f-8f03-4508-9ca9-75799a42abd9', '53ff6d95-9163-499b-86a9-06d82061d6f5', 'Quando tiver vencido este ser, você poderá retornar à encruzilhada'),
       (364, '6c896176-8db5-452e-8d2a-e4af923dc575', '53ff6d95-9163-499b-86a9-06d82061d6f5', 'Ou empurrar a alavanca');


------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (13, 'e8f879a7-d008-4f07-85f2-75ec14cbba78', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Sua cabeça dói e você se sente tonto ao se levantar. Os quatro homens começam a se movimentar e caminham em sua direção com suas armas apontadas. Você tateia pelo caminho junto à parede para chegar à porta sul, mas parece pouco provável que você vá conseguir. Seu pé escorrega em uma pedra solta e você cai no chão. Antes que você consiga se levantar, os seres já estão em cima de você.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (282, 'ce54e835-62e8-4578-a81b-2476b40bf98f', 'e8f879a7-d008-4f07-85f2-75ec14cbba78', 'Vá para 282');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (14, '63ca3be9-9bbd-48c2-8b73-781e28814a51', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Não há sinais de quaisquer passagens secretas, mas você subitamente ouve passos que vêm na sua direção. Para descobrir o que está se aproximando, vá para 161. Você terá que lutar contra mais esta criatura. Anote esta referência para que você saiba para onde retornar.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (161, 'f5f15769-3bd4-45dd-b8d6-a744473521c7', '63ca3be9-9bbd-48c2-8b73-781e28814a51', 'Descobrir o que está se aproximando'),
       (117, '73e9ca94-ad88-4527-9c4a-c4a6a3be090e', '63ca3be9-9bbd-48c2-8b73-781e28814a51', 'Se derrotar o monstro');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (15, '27580fbd-f241-4785-967f-7de870196611', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Enquanto você está sentado no banco comendo a sua refeição, começa a se sentir profundamente relaxado, e as dores de seu corpo parecem estar desaparecendo aos poucos. Este lugar de descanso é encantado. Você pode recuperar 2 pontos adicionais de ENERGIA, como também até a quantidade normal (mas somente se isso não ultrapassar seu índice Inicial de ENERGIA), e recuperar 1 ponto de HABILIDADE, se algum já tiver sido perdido.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (367, '2eefa1a3-b974-4513-821e-05a93c98b6e8', '27580fbd-f241-4785-967f-7de870196611', 'Quando estiver pronto para continuar, siga pela passagem');


------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (16, '0ae61280-0911-4e8e-9f1e-cb78b367650d', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Você desembainha a sua espada e, ao fazê-lo, o Ogro o ouve e se prepara para atacar: OGRO HABILIDADE 8 ENERGIA 10. Depois da segunda Série de Ataque, você poderá Fugir pela passagem.',
        'BATTLE');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (50, '01902f8f-e9e3-4b3c-aa1b-e1b77f8190de', '0ae61280-0911-4e8e-9f1e-cb78b367650d', 'Se derrotar o Ogro'),
       (269, '8654311d-cd30-4664-9669-98b014935297', '0ae61280-0911-4e8e-9f1e-cb78b367650d', 'Fugir pela passagem após a segunda série de ataque');


------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (17, '1b468c4a-092e-499b-9db5-0ee67a0ff1bd', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Usando a estaca de madeira e a marreta (ou uma marreta improvisada, se não estiver levando uma), você forma uma cruz e avança na direção do Vampiro, encurralando-o em um canto. Ele geme e tenta alcançá-lo, mas não pode se aproximar. Porém não vai ser fácil cravar a estaca em seu coração. Ao avançar, você tropeça e cai para a frente. Por obra e graça da sorte, a estaca voa e atinge a criatura que solta um grito. Teste a sua Sorte. Se você tiver sorte, a estaca penetra no coração do Vampiro. Se você não tiver sorte, o Vampiro sofre apenas um ferimento leve (deduza 3 pontos de sua ENERGIA) e atira você para o outro lado do aposento, na direção da porta oeste.',
        'TEST');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (327, 'ae21c9c1-4e4d-477d-af3a-1c41d6a9d5d0', '1b468c4a-092e-499b-9db5-0ee67a0ff1bd', 'Se teve sorte e matou o Vampiro (procurar tesouro)'),
       (380, '23a0e56f-cf80-48ac-ab39-cf956bf765f2', '1b468c4a-092e-499b-9db5-0ee67a0ff1bd', 'Fugir pela porta oeste (se não teve sorte)'),
       (144, '347df106-d35e-4dd0-a1ac-39084323805f', '1b468c4a-092e-499b-9db5-0ee67a0ff1bd', 'Continuar lutando (se não teve sorte)');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (18, '5d7d59e6-3faf-4efa-b81e-2d610bc98708', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Você anda para o oeste pela passagem. Após uns 50 metros mais ou menos, o caminho vira para o norte. Depois de andar dois ou três passos nesta direção, você ouve um ruído de desmoronamento embaixo de seus pés e tenta recuar, enquanto o chão desaba. Teste a sua Sorte. Se você tiver sorte, consegue pular rapidamente para trás antes que se abra um poço. Se você não tiver sorte é porque foi lento demais e acaba caindo mais de dois metros abaixo em um poço – perde um ponto de ENERGIA.',
        'TEST');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (261, '0b422c96-a311-4d30-92cf-ec5db5b1e9f6', '5d7d59e6-3faf-4efa-b81e-2d610bc98708', 'Se teve sorte (voltar para a encruzilhada)'),
       (348, 'ab519988-8fc8-4dd8-a974-a2949654b7c7', '5d7d59e6-3faf-4efa-b81e-2d610bc98708', 'Se não teve sorte');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (19, 'a96eea54-e307-4655-a237-1b603e788333', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'Estes dois seres cruéis são Goblins. Eles atacarão você, um de cada vez. Primeiro GOBLIN: HABILIDADE 5 | ENERGIA 5. Segundo GOBLIN: HABILIDADE 5 | ENERGIA 6.',
        'BATTLE');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (317, 'cbe7d6d0-2170-4ab5-ad34-7dbdc7325590', 'a96eea54-e307-4655-a237-1b603e788333', 'Se matar os Goblins');

------------------------------------------------------------------------------------------------------------------------

INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
VALUES (20, 'abfd016c-d1e6-4193-adab-e12ef8a3e551', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
        'O confronto começa. Você tem sua espada, eles têm suas armas. Eles atacam você, um de cada vez: Primeiro ANÃO: HABILIDADE 7 | ENERGIA 4. Segundo ANÃO: HABILIDADE 6 | ENERGIA 6. Terceiro ANÃO: HABILIDADE 7 | ENERGIA 5. Quarto ANÃO: HABILIDADE 7 | ENERGIA 5. Se a batalha estiver indo mal para o seu lado, você pode FUGIR pela porta: mas não se esqueça da sua penalidade pela Fuga.',
        'STORY');

INSERT INTO choice(destination_number, id, paragraph_id, description)
VALUES (376, 'acbfb0b8-13f4-4b80-8c00-69e6ef85e20c', 'abfd016c-d1e6-4193-adab-e12ef8a3e551', 'Se vencer a batalha'),
       (291, '9be5bb00-93dc-4b94-9e84-8824f7bad407', 'abfd016c-d1e6-4193-adab-e12ef8a3e551', 'Fugir pela porta');




------------------------------------------------------------------------------------------------------------------------
--
-- INSERT INTO paragraph(paragraph_number, id, story_id, description, type)
-- VALUES (, '', '5dba7832-7403-4e9b-b0e2-44f54f8154c0',
--         '',
--         'STORY');
--
-- INSERT INTO choice(destination_number, id, paragraph_id, description)
-- VALUES (, '', '', ''),
--        (, '', '', '');


