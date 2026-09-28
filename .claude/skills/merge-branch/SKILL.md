---
name: merge-branch
description: Merge the current session branch into develop, delete the branch and its worktree, and return the session to the main worktree. Use only when the user calls /merge-branch or explicitly asks to merge the session branch and delete it.
argument-hint: "[base branch, default develop]"
---

# Merge branch

Merge the branch of this session into the base branch, then delete the branch and the session
worktree. Do all steps without questions to the user. When a step says "stop", delete nothing
and report the reason.

## Terms

- `BASE`: the branch in the arguments, else `develop`.
- `B`: the current branch of the session.
- `S`: the session worktree, `git rev-parse --show-toplevel`.
- `M`: the main worktree, the parent directory of
  `git rev-parse --path-format=absolute --git-common-dir`.

## Steps

1. **Check.**
   - Stop if `B` is empty (detached HEAD) or `B` is `BASE`.
   - Commit all uncommitted work in `S` first, as the Git rules of the project tell.
   - Stop if `git rev-list --count BASE..B` is `0`: there is nothing to merge.
2. **Update `B` in `S`.** If `git merge-base --is-ancestor BASE B` fails, `BASE` has new
   commits:
   - Run `git merge BASE` in `S`.
   - Resolve all conflicts in `S`, keeping the intent of both sides, and commit.
   - Run `./gradlew detekt` and the tests of the modules that the merge touched. Fix failures in
     `S` and commit.
3. **Merge in `M`.**
   - Stop if `git -C M status --porcelain` is not empty.
   - Stop if `git worktree list --porcelain` shows `BASE` checked out in a worktree other than
     `M`.
   - Run `git -C M checkout BASE`.
   - If `git merge-base --is-ancestor BASE B` fails again, another session merged meanwhile:
     go back to step 2.
   - Run `git -C M merge --no-ff B -m "Merge branch 'B' into BASE"`.
4. **Leave `S`.** Call `ExitWorktree` with `action: "remove"`. The session returns to `M`.
   - If `ExitWorktree` reports that there is no worktree session, run
     `git -C M worktree remove S`, use absolute paths in `M` from now on, and tell the user to
     start the next session in `M`.
5. **Delete the branches** from `M`:
   - `git -C M branch -d B`.
   - If `S` was made by `claude -w <name>` and the branch `worktree-<name>` still exists,
     `git -C M branch -d worktree-<name>`.
   - Use `-d` only. If git refuses, keep the branch and report it.
6. **Report** the merge commit (`git -C M log --oneline -1`), the deleted branches, the branches
   kept, and that `M` is on `BASE`.
