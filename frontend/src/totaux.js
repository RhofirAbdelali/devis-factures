const arrondi = (n) => Math.round((n + Number.EPSILON) * 100) / 100

export function totalLigne(ligne) {
  const ht = arrondi((Number(ligne.quantite) || 0) * (Number(ligne.prixUnitaireHt) || 0))
  const tva = arrondi((ht * (Number(ligne.tauxTva) || 0)) / 100)
  return { ht, tva }
}

export function totaux(lignes) {
  const somme = lignes.reduce(
    (acc, l) => {
      const { ht, tva } = totalLigne(l)
      return { ht: acc.ht + ht, tva: acc.tva + tva }
    },
    { ht: 0, tva: 0 },
  )
  const ht = arrondi(somme.ht)
  const tva = arrondi(somme.tva)
  return { ht, tva, ttc: arrondi(ht + tva) }
}

export const euros = (n) =>
  new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(n)
