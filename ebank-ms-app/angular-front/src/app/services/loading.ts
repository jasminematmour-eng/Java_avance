import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class Loading {
  readonly isLoading = signal(false);

  setLoading(value: boolean) {
    this.isLoading.set(value);
  }
}
