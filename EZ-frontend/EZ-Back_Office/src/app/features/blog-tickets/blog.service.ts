import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type SentimentType = 'POSITIVE' | 'NEGATIVE' | 'NEUTRAL';
export type ReactionType = 'LIKE' | 'LOVE' | 'CELEBRATE' | 'SUPPORT';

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

export interface PostComment {
  id: number;
  authorId: number;
  content: string;
  createdAt: string;
  updatedAt: string;
  postId: number;
}

export interface Reaction {
  id: number;
  userId: number;
  type: ReactionType;
  createdAt: string;
  postId: number;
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

export interface CommentWithSentiment {
  id: number;
  authorId: number;
  content: string;
  createdAt: string;
  postId: number;
  sentiment: SentimentType;
  score: number;
}

export interface SentimentSummary {
  postId: number;
  totalComments: number;
  positive: number;
  negative: number;
  neutral: number;
  dominantSentiment: SentimentType;
}

@Injectable({ providedIn: 'root' })
export class BlogAdminService {
  private readonly BASE = 'http://localhost:8888/api/blog-service/api';

  constructor(private http: HttpClient) {}

  // ── Posts CRUD ─────────────────────────────────────────────
  getAllPosts(): Observable<PostSummary[]> {
    return this.http.get<PostSummary[]>(`${this.BASE}/posts`);
  }

  getPostById(id: number): Observable<Post> {
    return this.http.get<Post>(`${this.BASE}/posts/${id}`);
  }

  createPost(payload: { authorId: number; content: string; title?: string | null; imageUrl?: string | null }): Observable<Post> {
    return this.http.post<Post>(`${this.BASE}/posts`, payload);
  }

  updatePost(id: number, payload: { content: string; title?: string | null; imageUrl?: string | null; removeImage?: boolean }): Observable<Post> {
    return this.http.put<Post>(`${this.BASE}/posts/${id}`, payload);
  }

  deletePost(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/posts/${id}`);
  }

  getTrendingPosts(limit = 10): Observable<TrendingPost[]> {
    return this.http.get<TrendingPost[]>(`${this.BASE}/posts/trending?limit=${limit}`);
  }

  // ── Comments CRUD ──────────────────────────────────────────
  getCommentsByPost(postId: number): Observable<PostComment[]> {
    return this.http.get<PostComment[]>(`${this.BASE}/comments/post/${postId}`);
  }

  createComment(payload: { authorId: number; content: string; postId: number }): Observable<PostComment> {
    return this.http.post<PostComment>(`${this.BASE}/comments`, payload);
  }

  updateComment(commentId: number, content: string): Observable<PostComment> {
    return this.http.put<PostComment>(`${this.BASE}/comments/${commentId}`, { content });
  }

  deleteComment(commentId: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/comments/${commentId}`);
  }

  getAllCommentsWithSentiment(): Observable<CommentWithSentiment[]> {
    return this.http.get<CommentWithSentiment[]>(`${this.BASE}/comments/all-with-sentiment`);
  }

  getSentimentSummary(postId: number): Observable<SentimentSummary> {
    return this.http.get<SentimentSummary>(`${this.BASE}/comments/post/${postId}/sentiment-summary`);
  }

  // ── Reactions ──────────────────────────────────────────────
  getReactionsByPost(postId: number): Observable<Reaction[]> {
    return this.http.get<Reaction[]>(`${this.BASE}/reactions/post/${postId}`);
  }

  deleteReaction(postId: number, userId: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/reactions/post/${postId}/user/${userId}`);
  }
}
