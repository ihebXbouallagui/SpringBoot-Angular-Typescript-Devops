import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Post {
  id: number;
  authorId: number;
  title: string | null;
  content: string;
  imageUrl?: string | null;
  createdAt: string;
  updatedAt: string;
  comments: PostComment[];
  reactions: Reaction[];
}

export interface PostSummary {
  id: number;
  authorId: number;
  title: string | null;
  content: string;
  imageUrl?: string | null;
  createdAt: string;
  updatedAt: string;
  commentsCount: number;
  reactionsCount: number;
}

export interface TrendingPost {
  id: number;
  authorId: number;
  content: string;
  imageUrl?: string | null;
  createdAt: string;
  updatedAt: string;
  commentsCount: number;
  reactionsCount: number;
  trendingScore: number;
}

export interface PostComment {
  id: number;
  authorId: number;
  content: string;
  createdAt: string;
  updatedAt: string;
  postId: number;
}

export interface CommentWithSentiment {
  id: number;
  authorId: number;
  content: string;
  createdAt: string;
  postId: number;
  sentiment: 'POSITIVE' | 'NEGATIVE' | 'NEUTRAL';
  score: number;
}

export interface SentimentSummary {
  postId: number;
  totalComments: number;
  positive: number;
  negative: number;
  neutral: number;
  dominantSentiment: 'POSITIVE' | 'NEGATIVE' | 'NEUTRAL';
}

export type ReactionType = 'LIKE' | 'LOVE' | 'CELEBRATE' | 'SUPPORT';

export interface Reaction {
  id: number;
  userId: number;
  type: ReactionType;
  createdAt: string;
  postId: number;
}

@Injectable({ providedIn: 'root' })
export class BlogService {
  private readonly BASE = 'http://localhost:8888/api/blog-service/api';

  constructor(private http: HttpClient) {}

  // ── Posts ──────────────────────────────────────────────────
  getAllPosts(): Observable<PostSummary[]> {
    return this.http.get<PostSummary[]>(`${this.BASE}/posts`);
  }

  getPostById(id: number): Observable<Post> {
    return this.http.get<Post>(`${this.BASE}/posts/${id}`);
  }

  createPost(payload: { authorId: number; title?: string | null; content: string; imageUrl?: string | null }): Observable<Post> {
    return this.http.post<Post>(`${this.BASE}/posts`, payload);
  }

  updatePost(id: number, payload: { content: string; title?: string | null; imageUrl?: string | null; removeImage?: boolean }): Observable<Post> {
    return this.http.put<Post>(`${this.BASE}/posts/${id}`, payload);
  }

  deletePost(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/posts/${id}`);
  }

  getTrendingPosts(limit: number = 5): Observable<TrendingPost[]> {
    return this.http.get<TrendingPost[]>(`${this.BASE}/posts/trending?limit=${limit}`);
  }

  // ── Comments ───────────────────────────────────────────────
  getCommentsByPost(postId: number): Observable<PostComment[]> {
    return this.http.get<PostComment[]>(`${this.BASE}/comments/post/${postId}`);
  }

  createComment(payload: { authorId: number; content: string; postId: number }): Observable<PostComment> {
    return this.http.post<PostComment>(`${this.BASE}/comments`, payload);
  }

  getAllCommentsWithSentiment(): Observable<CommentWithSentiment[]> {
    return this.http.get<CommentWithSentiment[]>(`${this.BASE}/comments/all-with-sentiment`);
  }

  getSentimentSummary(postId: number): Observable<SentimentSummary> {
    return this.http.get<SentimentSummary>(`${this.BASE}/comments/post/${postId}/sentiment-summary`);
  }

  // ── Reactions ──────────────────────────────────────────────
  addReaction(payload: { userId: number; postId: number; type: ReactionType }): Observable<Reaction> {
    return this.http.post<Reaction>(`${this.BASE}/reactions`, payload);
  }

  getReactionsByPost(postId: number): Observable<Reaction[]> {
    return this.http.get<Reaction[]>(`${this.BASE}/reactions/post/${postId}`);
  }

  deleteReaction(postId: number, userId: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/reactions/post/${postId}/user/${userId}`);
  }
}

