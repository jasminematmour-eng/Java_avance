import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { finalize } from 'rxjs';
import { Loading } from '../services/loading';

export const loadingInterceptorInterceptor: HttpInterceptorFn = (req, next) => {
  const loading = inject(Loading);
  loading.setLoading(true);
  return next(req).pipe(finalize(() => loading.setLoading(false)));
};
