import { Injectable } from '@angular/core';
import { Category } from '../models/category.model';

@Injectable({ providedIn: 'root' })
export class CategoryService {
  private categories: Category[] = [
    { id: 1, name: 'Salaire' },
    { id: 2, name: 'Alimentation' },
    { id: 3, name: 'Transport' },
    { id: 4, name: 'Loisirs' },
    { id: 5, name: 'Santé' },
    { id: 6, name: 'Factures' },
    { id: 7, name: 'Éducation' },
    { id: 8, name: 'Autres' },
  ];

  getCategories(): Category[] {
    return this.categories;
  }
}