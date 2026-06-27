import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function expiryAfterIssueValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const group = control.parent;
    if (!group) return null;
    const issue = group.get('issueDate')?.value;
    const expiry = group.get('expiryDate')?.value;
    if (!issue || !expiry) return null;
    if (new Date(expiry) <= new Date(issue)) {
      return { expiryAfterIssue: 'La date d\'expiration doit être postérieure à la date d\'émission' };
    }
    return null;
  };
}
