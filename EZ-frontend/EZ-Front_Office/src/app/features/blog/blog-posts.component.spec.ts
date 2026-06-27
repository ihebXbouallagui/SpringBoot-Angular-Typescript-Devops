import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { of } from 'rxjs';
import {
  BlogService,
  Post,
  PostComment,
  PostSummary,
  Reaction,
  TrendingPost,
} from '../../core/services/blog.service';
import { BlogPostsComponent } from './blog-posts.component';

describe('BlogPostsComponent', () => {
  let fixture: ComponentFixture<BlogPostsComponent>;
  let component: BlogPostsComponent;
  let blogService: jasmine.SpyObj<BlogService>;

  const makePostSummary = (overrides: Partial<PostSummary> = {}): PostSummary => ({
    id: 1,
    authorId: 1,
    title: 'Post title',
    content: 'Post content',
    imageUrl: null,
    createdAt: '2026-01-01T10:00:00.000Z',
    updatedAt: '2026-01-01T10:00:00.000Z',
    commentsCount: 0,
    reactionsCount: 0,
    ...overrides,
  });

  const makePost = (overrides: Partial<Post> = {}): Post => ({
    ...makePostSummary(overrides),
    comments: [],
    reactions: [],
    ...overrides,
  } as Post);

  beforeEach(async () => {
    blogService = jasmine.createSpyObj<BlogService>('BlogService', [
      'getAllPosts',
      'getTrendingPosts',
      'createPost',
      'getPostById',
      'createComment',
      'getReactionsByPost',
      'addReaction',
      'deletePost',
      'deleteReaction',
    ]);

    const createdPost = makePost({ id: 2, title: null });
    const createdComment: PostComment = {
      id: 100,
      authorId: 1,
      content: 'Comment',
      createdAt: '2026-01-01T10:00:00.000Z',
      updatedAt: '2026-01-01T10:00:00.000Z',
      postId: 1,
    };
    const reaction: Reaction = {
      id: 300,
      userId: 1,
      type: 'LOVE',
      createdAt: '2026-01-01T10:00:00.000Z',
      postId: 1,
    };
    const trending: TrendingPost = {
      id: 1,
      authorId: 1,
      content: 'Trending content',
      imageUrl: null,
      createdAt: '2026-01-01T10:00:00.000Z',
      updatedAt: '2026-01-01T10:00:00.000Z',
      commentsCount: 0,
      reactionsCount: 0,
      trendingScore: 10,
    };

    blogService.getAllPosts.and.returnValue(of([makePostSummary()]));
    blogService.getTrendingPosts.and.returnValue(of([trending]));
    blogService.createPost.and.returnValue(of(createdPost));
    blogService.getPostById.and.returnValue(of(makePost()));
    blogService.createComment.and.returnValue(of(createdComment));
    blogService.getReactionsByPost.and.returnValue(of([]));
    blogService.addReaction.and.returnValue(of(reaction));
    blogService.deletePost.and.returnValue(of(void 0));
    blogService.deleteReaction.and.returnValue(of(void 0));

    await TestBed.configureTestingModule({
      imports: [BlogPostsComponent],
      providers: [{ provide: BlogService, useValue: blogService }],
    }).compileComponents();

    fixture = TestBed.createComponent(BlogPostsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and load posts/trending on init', () => {
    expect(component).toBeTruthy();
    expect(blogService.getAllPosts).toHaveBeenCalled();
    expect(blogService.getTrendingPosts).toHaveBeenCalledWith(5);
    expect(component.posts.length).toBe(1);
    expect(component.trendingPosts.length).toBe(1);
  });

  it('should not call createPost when content is empty', () => {
    component.createModel.content = '   ';
    component.submitCreate();
    expect(blogService.createPost).not.toHaveBeenCalled();
  });

  it('should create a post with image and nullable title', fakeAsync(() => {
    component.openCreateModal();
    component.createModel.title = '   ';
    component.createModel.content = 'A new post';
    component.createModel.imageUrl = 'data:image/png;base64,AAAA';

    component.createPost();
    tick(650);

    expect(blogService.createPost).toHaveBeenCalledWith({
      authorId: 1,
      title: null,
      content: 'A new post',
      imageUrl: 'data:image/png;base64,AAAA',
    });
    expect(component.modalCreate).toBeFalse();
    expect(component.createModel.content).toBe('');
    expect(component.createModel.imageUrl).toBeNull();
  }));

  it('should not call reaction API when selecting the same reaction type', () => {
    component.userReactions[1] = 'LIKE';
    component.addReaction(1, 'LIKE');
    expect(blogService.getReactionsByPost).not.toHaveBeenCalled();
    expect(blogService.addReaction).not.toHaveBeenCalled();
  });

  it('should add a reaction and update local counter when user had no previous reaction', () => {
    component.posts = [makePostSummary({ id: 1, reactionsCount: 0 })];
    blogService.getReactionsByPost.and.returnValue(of([]));

    component.addReaction(1, 'LOVE');

    expect(blogService.getReactionsByPost).toHaveBeenCalledWith(1);
    expect(blogService.addReaction).toHaveBeenCalledWith({
      userId: 1,
      postId: 1,
      type: 'LOVE',
    });
    expect(component.userReactions[1]).toBe('LOVE');
    expect(component.posts[0].reactionsCount).toBe(1);
  });
});
