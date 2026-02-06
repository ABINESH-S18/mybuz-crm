import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const authService = inject(AuthService);

  // 1️⃣ Not authenticated → Login
  if (!authService.isAuthenticated()) {
    return router.createUrlTree(['/login']);
  }

  // 2️⃣ Permission check (optional but recommended)
  const requiredPermission = route.data?.['permission'];

  if (requiredPermission && !authService.hasPermission(requiredPermission)) {
    return router.createUrlTree(['/access-denied']);
  }

  // 3️⃣ All good
  return true;
};




