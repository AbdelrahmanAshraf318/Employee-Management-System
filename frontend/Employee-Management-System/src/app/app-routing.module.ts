import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { UserComponent } from './components/user/user.component';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { AuthGuard } from './guards/auth.guard';
import { HomeComponent } from './components/home/home.component';
import { EmployeeComponentComponent } from './components/employee-component/employee-component.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login',   component: LoginComponent },       // show Login at “/login”
  { path: 'register', redirectTo: 'login', pathMatch: 'full' },
  { path: 'dashboard', component: EmployeeComponentComponent, canActivate: [AuthGuard] },
  {
    path: 'user',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
