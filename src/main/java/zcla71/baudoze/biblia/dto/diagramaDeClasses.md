```mermaid
classDiagram
    class BibliaLista {
        +Long id
        +String nome
        +String idioma
        +Integer livros
        +String fonte
        +String getBandeira()
        +String getFonteDominio()
    }

    class LivroLista {
        +Long id
        +Long bibliaId
        +String sigla
        +String nome
    }

    class LivroNavegacao {
        +Long id
        +String sigla
        +String nome
        +List~CapituloNavegacao~ capitulos
    }

    class CapituloNavegacao {
        +Long id
        +Long livroId
        +String numero
    }

    class VersiculoLista {
        +Long id
        +Long bibliaId
        +Long livroId
        +Long capituloId
        +String numero
        +String texto
    }

    LivroNavegacao "1" *-- "0..*" CapituloNavegacao : capitulos
```
