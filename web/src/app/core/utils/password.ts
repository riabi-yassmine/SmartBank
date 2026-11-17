export const PASSWORD_MIN_LENGTH = 8;

export const PASSWORD_RULE_MESSAGE =
  `Le mot de passe doit contenir au moins ${PASSWORD_MIN_LENGTH} caractères, avec des lettres et des chiffres.`;

export interface PasswordCheck {
  length: boolean;
  letter: boolean;
  digit: boolean;
  valid: boolean;
}

export function checkPassword(password: string): PasswordCheck {
  const length = password.length >= PASSWORD_MIN_LENGTH;
  const letter = /\p{L}/u.test(password);
  const digit = /\d/.test(password);
  return { length, letter, digit, valid: length && letter && digit };
}