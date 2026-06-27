import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./features/home/home.component').then(m => m.HomeComponent),
    data: { animation: 'home' }
  },
  {
    path: 'courses',
    children: [
      {
        path: '',
        loadComponent: () => import('./features/courses/courses.component').then(m => m.CoursesComponent),
        data: { animation: 'courses' }
      },
    ]
  },
  
  {
    path: 'certifications',
    loadComponent: () => import('./features/certifications/certifications.component').then(m => m.CertificationsComponent),
    data: { animation: 'certifications' }
  },
  {
    path: 'portfolio',
    children: [
      {
        path: '',
        loadComponent: () => import('./features/portfolio/portfolio-list/portfolio-list.component').then(m => m.PortfolioListComponent),
        data: { animation: 'portfolio' }
      },
      {
        path: 'certificates/:id',
        loadComponent: () => import('./features/portfolio/portfolio-details/portfolio-details.component').then(m => m.PortfolioDetailsComponent),
        data: { animation: 'portfolioDetails' }
      }
    ]
  },
  {
    path: 'public/certificates/share/:token',
    loadComponent: () => import('./features/portfolio/public-certificate/public-certificate.component').then(m => m.PublicCertificateComponent),
    data: { animation: 'publicCertificate' }
  },
  {
    path: 'jobs',
    children: [
      {
        path: '',
        loadComponent: () => import('./features/jobs/jobs.component').then(m => m.JobsComponent),
        data: { animation: 'jobs' }
      },
      {
        path: ':id',
        loadComponent: () => import('./features/job-detail/job-detail.component').then(m => m.JobDetailComponent),
        data: { animation: 'jobDetail' }
      },
      {
        path: ':id/apply',
        loadComponent: () => import('./features/postulations/apply-job.component').then(m => m.ApplyJobComponent),
        data: { animation: 'applyJob' }
      }
    ]
  },
  {
    path: 'cv-matcher',
    loadComponent: () => import('./features/cv-matcher/cv-matcher.component').then(m => m.CvMatcherComponent),
    data: { animation: 'cvMatcher' }
  },
  {
    path: 'hackathons',
    loadComponent: () => import('./features/hackathons/hackathons.component').then(m => m.HackathonsComponent),
    data: { animation: 'hackathons' }
  },
  {
    path: 'ide/:hackathonId',
    loadComponent: () => import('./features/hackathons/ide/ide').then(m => m.IdeComponent),
    data: { animation: 'ide' }
  },
  {
    path: 'blog',
    loadComponent: () => import('./features/blog/blog-posts.component').then(m => m.BlogPostsComponent),
    data: { animation: 'blog' }
  },
  {
    path: 'tickets',
    loadComponent: () => import('./features/blog/blog.component').then(m => m.BlogComponent),
    data: { animation: 'tickets' }
  },
  {
    path: 'packs',
    children: [
      {
        path: '',
        loadComponent: () => import('./features/packs/packs.component').then(m => m.PacksComponent),
        data: { animation: 'packs' }
      },
      {
        path: ':id',
        loadComponent: () => import('./features/pack-detail/pack-detail.component').then(m => m.PackDetailComponent),
        data: { animation: 'packDetail' }
      }
    ]
  },
  {
    path: 'messaging',
    loadComponent: () => import('./features/messaging/messaging.component').then(m => m.MessagingComponent),
    canActivate: [authGuard],
    data: { animation: 'messaging' }
  },
  {
    path: 'chatbot',
    loadComponent: () => import('./features/chatbot/chatbot.component').then(m => m.ChatbotComponent),
    canActivate: [authGuard],
    data: { animation: 'chatbot' }
  },
  {
    path: 'communication',
    loadComponent: () => import('./features/communication/communication.component').then(m => m.CommunicationComponent),
    data: { animation: 'communication' }
  },
  {
    path: 'profile',
    loadComponent: () => import('./features/profile/profile.component').then(m => m.ProfileComponent),
    canActivate: [authGuard],
    data: { animation: 'profile' }
  },
  {
    path: 'rewards',
    loadComponent: () => import('./features/rewards-center/rewards-center.component').then(m => m.RewardsCenterComponent),
    canActivate: [authGuard],
    data: { animation: 'rewards' }
  },
  {
    path: 'quiz/:id',
    loadComponent: () => import('./features/rewards/quiz.component').then(m => m.QuizComponent),
    canActivate: [authGuard],
    data: { animation: 'quiz' }
  },
  {
    path: 'login',
    loadComponent: () => import('./features/login/login.component').then(m => m.LoginComponent),
    data: { animation: 'login' }
  },
  {
    path: 'register',
    loadComponent: () => import('./features/register/register.component').then(m => m.RegisterComponent),
    data: { animation: 'register' }
  },
  {
    path: '**',
    redirectTo: ''
  }
];
