# GinXav News

## Descrição

GinXav News é uma aplicação Android desenvolvida com o objetivo principal de fornecer notícias de Moçambique, com um foco especial em permitir que jornalistas locais (inicialmente, a minha namorada Ginovencia Joana Manjate) publiquem as suas próprias notícias e reportagens. Para além do conteúdo local, a aplicação integra-se com a [NewsAPI](https://newsapi.org/) para oferecer um leque abrangente de notícias de todo o mundo, mantendo os utilizadores informados sobre os acontecimentos globais.

## Funcionalidades Principais

*   **Notícias Locais e Globais:** Acesso a notícias de Moçambique e do resto do mundo.
*   **Publicação de Conteúdo (Futuro):** Plataforma para jornalistas publicarem os seus artigos (funcionalidade em desenvolvimento/a ser expandida).
*   **Categorias de Notícias:** Filtre notícias por categorias como Geral, Negócios, Tecnologia, etc.
*   **Pesquisa de Notícias:** Encontre artigos específicos através da funcionalidade de pesquisa.
*   **Autenticação de Utilizadores:** Sistema de login para utilizadores (via Firebase).
*   **Interface Intuitiva:** Design focado na facilidade de navegação e leitura.

## Configuração do Ambiente de Desenvolvimento

Para compilar e executar o projeto GinXav no seu ambiente de desenvolvimento, siga os passos abaixo:

1.  **Clonar o Repositório:**
    ```bash
    git clone <https://github.com/Xavier-Ilacinho/GinoNews.git>
    cd GinXav
    ```
2.  **Abrir no Android Studio:**
    *   Abra o projeto na versão mais recente do Android Studio.

3.  **Configuração do Firebase:**
    *   Este projeto utiliza Firebase para funcionalidades como autenticação.
    *   Crie o seu próprio projeto Firebase em [https://console.firebase.google.com/](https://console.firebase.google.com/).
    *   Adicione uma aplicação Android ao seu projeto Firebase com o nome de pacote `com.example.ginxav` (verifique o `build.gradle` do módulo `app` para confirmar o `applicationId`).
    *   Descarregue o ficheiro `google-services.json` das configurações do seu projeto Firebase e coloque-o no diretório `app/` do projeto GinXav.
    *   Ative os métodos de autenticação que pretende usar no Firebase (ex: Email/Palavra-passe, Google Sign-In).

4.  **Chave da API NewsAPI:**
    *   A aplicação utiliza a [NewsAPI](https://newsapi.org/) para obter notícias globais.
    *   É necessário obter a sua própria chave de API gratuita no site da NewsAPI.
    *   Atualmente, a chave da API está codificada diretamente em `Menu_Activity.java` (`private static final String API_KEY = "SUA_CHAVE_AQUI";`).
    *   **Importante:** Por razões de segurança, é altamente recomendável mover a chave da API para um local mais seguro, como o ficheiro `local.properties` (que não deve ser versionado) ou como um `buildConfigField` no seu ficheiro `build.gradle`.

    *Exemplo com `local.properties`:*
    1.  Crie um ficheiro `local.properties` na raiz do projeto (se ainda não existir).
    2.  Adicione a seguinte linha, substituindo `SUA_CHAVE_API_NEWSAPI` pela sua chave:
        ```properties
        NEWS_API_KEY="SUA_CHAVE_API_NEWSAPI"
        ```
    3.  Acesse esta chave no seu `build.gradle` (nível do módulo `app`) e defina-a como um `buildConfigField`:
        ```gradle
        android {
            // ...
            defaultConfig {
                // ...
                buildConfigField "String", "NEWS_API_KEY", "\"${getApiKey('NEWS_API_KEY')}\""
            }
        }

        def getApiKey(String propertyName) {
            Properties properties = new Properties()
            properties.load(new FileInputStream(rootProject.file("local.properties")))
            return properties.getProperty(propertyName)
        }
        ```
    4.  Em `Menu_Activity.java`, substitua a chave codificada por:
        ```java
        private static final String API_KEY = BuildConfig.NEWS_API_KEY;
        ```
    5. Não se esqueça de adicionar `local.properties` ao seu ficheiro `.gitignore`.

5.  **Compilar e Executar:**
    *   Compile e execute a aplicação num dispositivo Android ou emulador.

## Tecnologias Utilizadas

*   Android Nativo (Java)
*   Firebase (Autenticação, possivelmente Realtime Database/Firestore e Storage para conteúdo de jornalistas no futuro)
*   NewsAPI
*   Volley (para requisições de rede)
*   Glide (para carregamento de imagens)
*   Material Components para Android

## Como Contribuir (Exemplo)

Se desejar contribuir para o desenvolvimento do GinXav:

1.  Faça um Fork do projeto.
2.  Crie uma branch para a sua feature (`git checkout -b feature/NovaFuncionalidade`).
3.  Faça commit das suas alterações (`git commit -m 'Adiciona NovaFuncionalidade'`).
4.  Faça push para a branch (`git push origin feature/NovaFuncionalidade`).
5.  Abra um Pull Request.

---
