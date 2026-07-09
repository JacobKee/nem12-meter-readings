# Assessment write-up

## Q1. Rationale for the technologies used

I chose Kotlin because it's the backend technology that the company uses. Although I'm more proficient in .NET and TypeScript, working alongside an AI coding assistant let me build this project confidently in Kotlin despite that gap, while still applying the same engineering judgement I'd bring to a stack I know better.

## Q2. What I would have done differently with more time

With more time, I would add automated test coverage, connect the application to a real database rather than generating SQL text to be run manually, and set up a proper cloud deployment pipeline.

## Q3. Rationale for the design choices

I went with a streaming design (parse and write the file line by line instead of loading it all
into memory) so it can handle large files without blowing up memory. I also batched the `INSERT`
statements instead of writing one per row, made bad records fail loudly with the line number
instead of silently skipping them, and added `ON CONFLICT DO NOTHING` so the generated SQL is safe
to re-run if a load fails partway through.
