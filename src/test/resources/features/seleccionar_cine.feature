# language: es
Característica: Selección de funciones en Cineplanet

  Escenario: Seleccionar función de Harry Potter
    Dado que abro la página de Cineplanet
    Cuando selecciono la película "Harry Potter y el cáliz de fuego [2005]"
    Y filtro por la ciudad "Arequipa" y el cine "CP Arequipa Mall Plaza"
    Y elijo una función disponible (preferencia "21:40")
    Entonces selecciono un asiento disponible
