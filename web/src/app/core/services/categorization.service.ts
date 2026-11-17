import { Injectable } from '@angular/core';

interface Rule {
  categoryId: number;
  keywords: string[];
}

@Injectable({ providedIn: 'root' })
export class CategorizationService {
  static readonly OTHER = 8; // catégorie « Autres »

  // Règles par mots-clés (comparées au libellé sans accents ni majuscules).
  // La première règle qui correspond gagne.
  private readonly rules: Rule[] = [
    { categoryId: 1, keywords: ['salaire', 'prime'] },
    { categoryId: 2, keywords: ['carrefour', 'monoprix', 'geant', 'courses', 'supermarche', 'epicerie', 'boulangerie', 'restaurant', 'pizza'] },
    { categoryId: 3, keywords: ['taxi', 'bolt', 'uber', 'louage', 'sncft', 'transtu', 'metro', 'essence', 'parking'] },
    { categoryId: 4, keywords: ['cinema', 'netflix', 'spotify', 'concert', 'sport', 'jeux'] },
    { categoryId: 5, keywords: ['pharmacie', 'clinique', 'medecin', 'hopital', 'laboratoire', 'dentiste'] },
    { categoryId: 6, keywords: ['steg', 'sonede', 'ooredoo', 'telecom', 'internet', 'loyer', 'facture'] },
    { categoryId: 7, keywords: ['ecole', 'universite', 'librairie', 'formation', 'inscription', 'cours '] },
  ];

  // US09 : retourne l'id de la catégorie selon le libellé de la transaction
  categorize(label: string): number {
    const text = this.normalize(label);
    for (const rule of this.rules) {
      if (rule.keywords.some(k => text.includes(k))) {
        return rule.categoryId;
      }
    }
    return CategorizationService.OTHER;
  }

  private normalize(value: string): string {
    return value
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, ''); // enlève les accents
  }
}